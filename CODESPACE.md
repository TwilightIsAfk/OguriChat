# GitHub Codespaces

1. Faça upload de todos os arquivos do ZIP para a raiz de um repositório GitHub.
2. Confirme que as pastas ocultas `.github/` e `.devcontainer/` também foram enviadas.
3. Abra **Code → Codespaces → Create codespace on main**.
4. Na primeira inicialização, o container instala Android SDK, NDK e CMake. O script gera o Gradle Wrapper se estiver ausente.
5. No terminal:
   ```bash
   ./gradlew assembleDebug
   ```
6. O APK fica em `app/build/outputs/apk/debug/app-debug.apk`.

Se o Codespaces não reconstruir automaticamente o container, use a paleta de comandos do VS Code: **Codespaces: Rebuild Container**.
