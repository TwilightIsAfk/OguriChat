package com.oguripet

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.util.DisplayMetrics
import android.view.WindowManager
import java.io.ByteArrayOutputStream
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Captures the user's display continuously only after the Android MediaProjection
 * consent dialog. Frames are held in memory; this service does not save or upload them.
 *
 * A vision model adapter must consume VisionFrames.latestJpeg to interpret pixels.
 */
class ScreenCaptureService : Service() {
  companion object {
    const val ACTION_START = "com.oguripet.screen.START"
    const val ACTION_STOP = "com.oguripet.screen.STOP"
    const val EXTRA_RESULT_CODE = "resultCode"
    const val EXTRA_RESULT_DATA = "resultData"
    private const val CHANNEL = "screen_vision"
    private const val NOTIFICATION_ID = 42
  }

  private var projection: MediaProjection? = null
  private var reader: ImageReader? = null
  private var display: VirtualDisplay? = null
  private var thread: HandlerThread? = null
  private var handler: Handler? = null
  private var lastFrameAt = 0L
  private val running = AtomicBoolean(false)

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    if (intent?.action == ACTION_STOP) {
      stopCapture()
      stopSelf()
      return START_NOT_STICKY
    }
    if (intent?.action != ACTION_START) return START_NOT_STICKY

    val code = intent.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED)
    @Suppress("DEPRECATION")
    val data = if (Build.VERSION.SDK_INT >= 33)
      intent.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
    else intent.getParcelableExtra(EXTRA_RESULT_DATA) as? Intent
    if (code != Activity.RESULT_OK || data == null) {
      stopSelf()
      return START_NOT_STICKY
    }

    createChannel()
    val stopIntent = PendingIntent.getService(
      this, 42, Intent(this, ScreenCaptureService::class.java).setAction(ACTION_STOP),
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val notification = Notification.Builder(this, CHANNEL)
      .setSmallIcon(android.R.drawable.ic_menu_view)
      .setContentTitle("OguriPet · visão em tempo real")
      .setContentText("A tela está sendo capturada. Toque em Parar para encerrar.")
      .setOngoing(true)
      .addAction(Notification.Action.Builder(null, "Parar", stopIntent).build())
      .build()

    if (Build.VERSION.SDK_INT >= 29) {
      startForeground(NOTIFICATION_ID, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
    } else startForeground(NOTIFICATION_ID, notification)

    startCapture(code, data)
    return START_NOT_STICKY
  }

  private fun createChannel() {
    if (Build.VERSION.SDK_INT >= 26) {
      getSystemService(NotificationManager::class.java).createNotificationChannel(
        NotificationChannel(CHANNEL, "Visão em tempo real", NotificationManager.IMPORTANCE_LOW)
      )
    }
  }

  private fun startCapture(code: Int, data: Intent) {
    if (running.get()) return
    val metrics = DisplayMetrics()
    @Suppress("DEPRECATION")
    (getSystemService(Context.WINDOW_SERVICE) as WindowManager).defaultDisplay.getRealMetrics(metrics)
    val scale = minOf(1f, 960f / metrics.widthPixels)
    val width = (metrics.widthPixels * scale).toInt().coerceAtLeast(1)
    val height = (metrics.heightPixels * scale).toInt().coerceAtLeast(1)
    val density = metrics.densityDpi

    thread = HandlerThread("OguriScreenCapture").also { it.start() }
    handler = Handler(thread!!.looper)
    reader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)
    val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
    projection = manager.getMediaProjection(code, data)
    projection?.registerCallback(object : MediaProjection.Callback() {
      override fun onStop() {
        stopSelf()
      }
    }, handler)
    display = projection?.createVirtualDisplay(
      "OguriPetScreen", width, height, density,
      DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, reader?.surface, null, handler
    )
    reader?.setOnImageAvailableListener({ source ->
      val now = System.currentTimeMillis()
      if (now - lastFrameAt < 1800) {
        source.acquireLatestImage()?.close()
        return@setOnImageAvailableListener
      }
      val image = source.acquireLatestImage() ?: return@setOnImageAvailableListener
      try {
        val plane = image.planes[0]
        val buffer = plane.buffer
        val pixelStride = plane.pixelStride
        val rowStride = plane.rowStride
        val rowPadding = rowStride - pixelStride * image.width
        val padded = Bitmap.createBitmap(
          image.width + rowPadding / pixelStride, image.height, Bitmap.Config.ARGB_8888
        )
        padded.copyPixelsFromBuffer(buffer)
        val frame = Bitmap.createBitmap(padded, 0, 0, image.width, image.height)
        padded.recycle()
        val bytes = ByteArrayOutputStream().use { out ->
          frame.compress(Bitmap.CompressFormat.JPEG, 65, out)
          out.toByteArray()
        }
        frame.recycle()
        VisionFrames.publish(bytes, now)
        lastFrameAt = now
      } finally {
        image.close()
      }
    }, handler)
    running.set(true)
    prefs.edit().putBoolean("screenLive", true).apply()
  }

  private fun stopCapture() {
    if (!running.getAndSet(false) && projection == null) return
    runCatching { display?.release() }
    display = null
    runCatching { reader?.close() }
    reader = null
    runCatching { projection?.stop() }
    projection = null
    VisionFrames.clear()
    prefs.edit().putBoolean("screenLive", false).apply()
    thread?.quitSafely()
    thread = null
    handler = null
    stopForeground(STOP_FOREGROUND_REMOVE)
  }

  override fun onDestroy() {
    stopCapture()
    super.onDestroy()
  }
}

/** Latest frame only: bounded memory, no disk persistence. */
object VisionFrames {
  @Volatile var latestJpeg: ByteArray? = null
    private set
  @Volatile var capturedAtMillis: Long = 0
    private set
  fun publish(jpeg: ByteArray, at: Long) {
    latestJpeg = jpeg
    capturedAtMillis = at
  }
  fun clear() {
    latestJpeg = null
    capturedAtMillis = 0
  }
}
