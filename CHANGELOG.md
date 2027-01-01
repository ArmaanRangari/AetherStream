# Changelog

All notable changes to **AetherStream** will be documented in this file.

## [v1.0.3] - 2027-01-02

### Player & Discover
- **Full Audio & Subtitle Language Names:** Displays accurate full language names (e.g., *English*, *Hindi*, *Spanish*, etc.) with ISO locale fallback instead of raw 2-letter codes in Audio and Subtitle Settings.
- **3-State Player Loop Control:** Upgraded the player loop button to cycle cleanly through **Repeat One**, **Repeat All**, and **Off**.
- **Cleaner TMDB Detail Page:** Removed the redundant *Watch Trailer* button from the Discover detail screen on mobile and TV.

## [v1.0.2] - 2026-12-31

### Player & Gestures
- **Hold for 2x Speed Gesture:** Tap and hold anywhere on the player to play at `2.0x` with a floating top-center `‹ 2x ›` pill; slide left or right while holding to adjust speed from `0.25x` to `4.0x` in `0.25x` steps with haptic ticks, and release to restore previous speed.
- **Gesture Controls Toggle:** Added **Hold for 2x Speed** in *Settings → Playback → Gesture Controls* (enabled by default and included in backup/restore).
- **3-DB Skip Segment Consensus:** Upgraded online Intro / Recap / Credits detection to query **TheIntroDB v3** (with file `duration_ms`), **IntroDB** (with `no_intro`/`no_recap`/`no_outro` absence flags), and **IntroHater** (with `verified`, `votes`, and `confidence`) in parallel using ±6s cluster majority voting and sanity bounds on top of embedded MKV chapters.
- **Skip UI & Seamless Next Episode:** Added floating *Skip Intro / Recap / Credits / Next Episode* pill, scrubber skip markers, background next-episode pre-warming with fresh TDLib file ID resolution, and gapless MPV auto-advance.
- **Smart Continue Watching Queue:** Resuming a single item from Continue Watching now automatically hydrates and sorts remaining episodes from that channel into the active queue.

### Titles & Home Screen
- **Clean Player Titles:** Formats episodes as `SxxExx · Episode Title`, strips release/codec noise, preserves split-file markers (`· Part X`), and strictly respects the *TMDB media titles* channel scope (All / Selected / Ignored).
- **Two-Line Home Cards + Episode Tags:** Added channel name as Line 2 and `SxxExx ·` prefixes on **Continue Watching** and **Recently Added** cards with single-line ellipsis for uniform row height.

### Fixes
- Fixed stray year/tag prefix leaking into player titles from tab-separated TMDB cache entries.
- Fixed Compose property delegate typing in `PlayerQueue.kt`.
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