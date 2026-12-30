# Contributing to Aether Stream

1. Fork the repository and create a branch from main.
2. Copy local.properties.example to local.properties and add your own Telegram/TMDB API keys.
3. Never commit local.properties, keystores, or personal tokens.
4. Keep mobile and Android TV code paths separated (isTv / isTvRuntime) and verify ./gradlew :app:assembleDebug succeeds before opening a PR.