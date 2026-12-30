# Changelog

All notable changes to **AetherStream** will be documented in this file.

## [v1.0.1] - 2026-12-31

### TMDB Metadata & Clean Media Cards
- **TMDB Media & Episode Titles:** Automatically resolves official movie titles and TV episode names from TMDB with persistent local caching (`episode_titles_cache.json`) and zero extra API calls for season episodes.
- **2-Line Metadata Layout:** Cards now show the clean title (including `Part X` for split movies) on Line 1, and `SxxExx` / Year · Resolution (`4K`, `1080p`, etc.) · Source (`WEB-DL`, `WEBRip`, `BluRay`, `REMUX`, `Telesync`, etc.) · File Size on Line 2.
- **Smart Metadata Fallback:** Extracts resolution and source tags from item title, filename, and caption, falling back to the channel title when split parts omit them.
- **App-Wide Clean Titles:** Applied across Channel grids, Continue Watching, Recently Added, and Search.

### Music Videos
- **Clean Music Titles + Marquee:** Locally parses pipe/dash-separated song titles into Song Name (Line 1) and Movie/Artist metadata (Line 2) with smooth right-to-left marquee scrolling when overflowing.
- **16:9 YouTube Thumbnails:** Fetches high-resolution 16:9 thumbnails from YouTube for music videos and caches them locally.

### Appearance & Library Controls
- **TMDB Metadata Settings:** Added independent toggles in **Settings → Appearance** for **TMDB channel covers**, **TMDB media thumbnails**, and **TMDB media titles** (all enabled by default).
- **Per-Feature Apply / Ignore Lists:** Each of the three TMDB options now has its own **All channels (ignore checked)** or **Only checked channels** picker, with hidden channels filtered out and checked channels sorted to the top.
- **Long-Press Library Reorder:** Removed the persistent **Reorder** button from the Library header—long-press any Library tile to reorder.

### Performance & Bug Fixes
- **Faster Startup & Seeking:** Fixed `TdlibStreamProxy` startup and random-seek delays by immediately aborting stale HTTP Range streams on seek, kickstarting TDLib downloads inside `serve()`, using the `cachedFiles` fast-path, and removing `stream-lavf-o` reconnect overhead on localhost.
- **Fixed Thumbnail Mismatches:** Verified cached TDLib `fileId`s against live TDLib once per session so excluded channels always display their actual Telegram thumbnails.

---

## [v1.0.0]
- Initial release of AetherStream for Android and Android TV.