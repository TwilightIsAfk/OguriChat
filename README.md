# OguriPet — projeto Android

Mascote flutuante para Android 12+ (arm64), com llama.cpp e modelo Qwen3 de texto. Projeto de fã para uso pessoal; personagem e imagens pertencem aos respectivos titulares.

## O que este pacote contém
- Projeto Android Kotlin/NDK original preservado.
- Mascote flutuante, chat por toque duplo, histórico, memória, troca de personagem e voz japonesa.
- Leitura de texto da tela pelo serviço de Acessibilidade (quando habilitado).
- **Motor de captura contínua da tela** usando a autorização oficial do Android (MediaProjection). A captura mantém somente o quadro JPEG mais recente na memória, não grava em disco e não envia imagens pela rede.
- Configuração de GitHub Actions para gerar APK.
- Configuração de GitHub Codespaces em `.devcontainer/`.

## Aviso importante sobre a visão por IA
Este pacote implementa a **captura contínua autorizada**, mas ainda NÃO implementa a interpretação visual dos pixels por uma IA. O modelo Qwen3 incluído é somente de texto; ele não consegue reconhecer imagens, cenas ou personagens. A classe `VisionFrames` disponibiliza o último quadro em memória para integrar um modelo multimodal posteriormente.

Portanto, ainda não é correto afirmar que Oguri já “enxerga e entende” a tela ou comenta espontaneamente o que acontece. Para concluir essa parte faltam:
1. escolher e integrar um modelo multimodal local compatível com Android/llama.cpp (incluindo o encoder visual e os arquivos corretos); e
2. configurar um provedor multimodal online, com endpoint e chave guardados de forma segura, além de consentimento explícito para envio de quadros.

O modo de captura só começa após você tocar em **Ativar visão em tempo real** e aceitar o diálogo do Android. A notificação persistente oferece **Parar**. A captura para quando o serviço é encerrado. Algumas telas protegidas pelo Android podem aparecer pretas ou não ser capturáveis. Não use a captura em telas com informações privadas.

## Abrir no GitHub Codespaces
1. Envie o conteúdo deste ZIP para a raiz de um repositório GitHub (inclua `.github` e `.devcontainer`).
2. No GitHub, abra **Code → Codespaces → Create codespace on main**.
3. Aguarde a configuração inicial do ambiente.
4. No terminal do Codespace execute:
   ```bash
   ./gradlew assembleDebug
   ```
5. O APK será gerado em:
   `app/build/outputs/apk/debug/app-debug.apk`

O `post-create.sh` gera o Gradle Wrapper 8.9 caso o JAR não esteja incluído no ZIP.

## Gerar APK pelo GitHub Actions
1. Envie todos os arquivos para a raiz do repositório.
2. Abra **Actions → Build APK → Run workflow**.
3. Aguarde a compilação e abra **Releases** para baixar o APK publicado pelo workflow.

O workflow baixa as imagens e o modelo definidos no próprio arquivo `.github/workflows/build.yml`. O APK é grande porque inclui um modelo GGUF. O fluxo original ainda baixa Qwen3-0.6B; modelos Qwen3-4B exigem selecionar e validar um arquivo GGUF compatível separadamente.

## Primeiro uso
1. Instale o APK e abra o OguriPet.
2. Carregue o modelo.
3. Conceda a permissão de sobreposição para mostrar o mascote.
4. Ative microfone/voz somente se desejar.
5. Para captura contínua, toque em **Ativar visão em tempo real** e aceite o pedido do Android. Uma notificação informa que a captura está ativa; use **Parar visão em tempo real** ou a ação da notificação para interromper.
6. Para leitura de textos, habilite separadamente o serviço de Acessibilidade nas configurações do Android.

## Limitações conhecidas
- A interpretação visual por IA e os comentários espontâneos ainda não estão conectados.
- O Qwen3 fornecido é um modelo de texto; não analisa imagens.
- A captura contínua consome bateria e memória.
- O modelo roda em CPU e pode responder lentamente.
- O modelo pode errar fatos sobre Umamusume.
- A voz japonesa depende de uma voz japonesa instalada no Android.
- O serviço de sobreposição pode ser encerrado por alguns fabricantes para economizar bateria.

## Estrutura de visão
- `ScreenCaptureService.kt`: captura contínua autorizada via MediaProjection.
- `VisionFrames`: mantém somente o último JPEG em memória.
- `ScreenReader.kt`: leitura de texto e identificação de aplicativos via Acessibilidade.
- `Core.kt`: IA local de texto e histórico.

**Estado:** captura contínua adicionada; análise visual multimodal ainda pendente. O projeto não foi compilado nem testado em aparelho nesta sessão.
