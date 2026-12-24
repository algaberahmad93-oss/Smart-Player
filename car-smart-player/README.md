# مشغّل ذكي — Car Smart Player

A lightweight Android head-unit player project, built as a clean implementation rather than modifying the previous failed app.

## Device targets
- Android 9 / API 28 and newer
- 32-bit ARM only: `armeabi-v7a`
- Portrait and landscape layouts
- Low-memory UI: native Android Views, no Compose, no thumbnail grid, one background worker
- Picture-in-Picture playback on Android 8+ devices that expose system PiP

## Open-source components
- NewPipe Extractor 0.26.5 (GPL-3.0-or-later): YouTube search and stream extraction
- AndroidX Media3 ExoPlayer 1.8.0 (Apache-2.0): media playback

## Build
GitHub Actions workflow: **Build Car Smart Player APK**.
The app package is `com.nexora.carplayer`.

## Current development status
This is the initial clean implementation. The APK must pass the remote build and be tested on the actual head unit before it can be called ready. YouTube may change its extraction requirements, and some videos may not provide a compatible progressive stream.
