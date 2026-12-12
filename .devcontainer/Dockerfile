FROM mcr.microsoft.com/devcontainers/java:1-17-bookworm

ARG ANDROID_SDK_ROOT=/opt/android-sdk
ENV ANDROID_SDK_ROOT=${ANDROID_SDK_ROOT}
ENV ANDROID_HOME=${ANDROID_SDK_ROOT}
ENV PATH=${PATH}:${ANDROID_SDK_ROOT}/cmdline-tools/latest/bin:${ANDROID_SDK_ROOT}/platform-tools

RUN apt-get update && apt-get install -y --no-install-recommends \\
    curl unzip zip git build-essential cmake ninja-build \\
    && rm -rf /var/lib/apt/lists/*

RUN mkdir -p ${ANDROID_SDK_ROOT}/cmdline-tools \\
    && curl -fL https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip -o /tmp/android-tools.zip \\
    && unzip -q /tmp/android-tools.zip -d /tmp/android-tools \\
    && mv /tmp/android-tools/cmdline-tools ${ANDROID_SDK_ROOT}/cmdline-tools/latest \\
    && rm -rf /tmp/android-tools /tmp/android-tools.zip \\
    && yes | ${ANDROID_SDK_ROOT}/cmdline-tools/latest/bin/sdkmanager --licenses >/dev/null \\
    && ${ANDROID_SDK_ROOT}/cmdline-tools/latest/bin/sdkmanager \\
       "platform-tools" "platforms;android-35" "build-tools;35.0.0" \\
       "ndk;27.0.12077973" "cmake;3.22.1"
