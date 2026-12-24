# FloatTube

A car-oriented YouTube video app build based on the complete NewPipe Android application (GPL-3.0-or-later), not on NewPipe Extractor alone.

## Build
GitHub Actions workflow: **Build FloatTube Android APK**. It checks out upstream NewPipe v0.29.3, applies FloatTube branding and a dedicated launcher icon, builds the release APK, and uploads it as an artifact.

## Floating video
The upstream application includes its real popup video player and declares Android's `SYSTEM_ALERT_WINDOW` permission. On the head unit, the user may still need to grant the system's “display over other apps” permission. No app can guarantee bypassing firmware-level restrictions without the device maker's privileges.

## Compatibility
The build uses upstream NewPipe's Android minimum SDK (21). The APK's ABI contents must be checked after build; compatibility with a specific Allwinner T3L head unit must be tested on that device.

## License
This derivative is based on NewPipe, licensed under GPL-3.0-or-later. Corresponding source and license notices must be preserved when distributing modified binaries.


Build workflow added; initial build will run on the next branch update.
