# Próxima etapa obrigatória: IA visual

A captura está implementada em `ScreenCaptureService.kt`. Ela publica um JPEG recente em `VisionFrames.latestJpeg` aproximadamente a cada 1,8 s.

Para implementar análise visual de verdade:
- Offline: escolher um VLM multimodal GGUF compatível com a versão de llama.cpp usada pelo projeto; integrar o encoder visual e a API multimodal nativa. O `jni.cpp` atual usa apenas `llama_model`/tokenização de texto e precisa ser ampliado.
- Online: escolher explicitamente um provedor de visão, adicionar tela de configuração de endpoint/chave, guardar credenciais com Android Keystore e enviar quadros somente após consentimento separado.
- Não enviar todos os quadros continuamente. Fazer amostragem adaptativa, limitar taxa e tamanho, descartar quadros redundantes e permitir pausa imediata.
- Adicionar um classificador de telas sensíveis e respeitar janelas seguras do Android.
- Para comentários espontâneos, usar limiar de relevância e intervalo mínimo entre falas, com opção para desligar.

Não tratar `VisionFrames.latestJpeg` como descrição sem executar um modelo visual. O modelo Qwen3 de texto não possui capacidade de visão.
