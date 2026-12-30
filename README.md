# Aether Stream

A local-first **Telegram Media Streaming Client** for **Android** and **Android TV**, built with **TDLib**, **libmpv + FFmpeg**, and **Jetpack Compose**.

## Features
- **Mobile & Android TV UI:** Dark glass mobile interface + dedicated Android TV Leanback layout with D-pad focus navigation and low-RAM optimizations.
- **Direct Telegram Streaming:** Byte-range HTTP streaming via a local NanoHTTPD proxy backed by TDLib chunked downloads.
- **libmpv + FFmpeg Player:** Hardware MediaCodec decoding, audio/subtitle track switching, custom subtitle styling, and online subtitle search.
- **TMDB Discover & Channel Art:** Browse Trending/Popular/Top Rated titles, search across Telegram channels, and generate 1:1 channel covers.
- **Privacy & Backup:** PIN-locked screens/channels/folders and encrypted settings backup/restore.

## Build from Source
1. Clone this repository and open it in Android Studio (JDK 17, Android SDK 37).
2. Copy `local.properties.example` to `local.properties` and add your own keys:
```properties
TG_API_ID=12345678
TG_API_HASH=your_telegram_api_hash
TMDB_API_KEY=your_tmdb_api_key
```
*(Get Telegram keys at [my.telegram.org](https://my.telegram.org) and a TMDB key at [themoviedb.org](https://www.themoviedb.org/settings/api).)*

3. Build:
```bash
./gradlew :app:assembleDebug
# or
./gradlew :app:assembleRelease
```

## AI Disclosure
This project was built with AI assistance (code generation, architecture, UI/UX optimization, and debugging), directed and tested by Armaan.

## Disclaimer
Aether Stream is an independent, unofficial Telegram client built on TDLib. It does not host or distribute any media content.

## License
Licensed under **GPL-3.0**. See [LICENSE](LICENSE).