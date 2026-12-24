# FloatTube minimal rebuild

## Goal
A small Android app for an Android 10 / ARMv7 (32-bit) car head unit:
- Search and open YouTube videos.
- Show the playing video in a borderless, movable, resizable floating window.
- Keep the interface limited to search, playback, and the floating-window controls.
- Offer account sign-in only through Google's/YouTube's official sign-in flow.

## Architecture decision
Do not embed the full NewPipe app. The existing NewPipe popup implementation is useful as a technical reference: its popup UI uses Android `WindowManager` with `TYPE_APPLICATION_OVERLAY` and a video surface. Reuse the concept, not the application.

The new app should contain only:
1. A small search/browse screen.
2. A video playback component.
3. A dedicated floating-window controller using Android `WindowManager`.
4. The minimum Android foreground-service and overlay permission handling needed on Android 10.

## Account sign-in constraint
A browser sign-in page does not automatically share YouTube's authenticated cookies with a separate native video extractor. Google may also block sign-in from embedded WebViews. Therefore, account login must be proven on the target device before it is advertised as working. Do not store Google passwords or imitate Google's login screen.

## Performance constraints
- Build only `armeabi-v7a` for the target device.
- Release build with code/resource shrinking.
- No downloads, feeds, history manager, file browser, subscriptions UI, settings catalogue, or unrelated NewPipe screens.
- Measure APK size and runtime memory; do not claim the app is lightweight until measured on the head unit.

## Acceptance tests
1. Release APK installs on Android 10 / ARMv7.
2. YouTube search and video playback work.
3. Floating video has no decorative frame, can be moved/resized, and remains above other apps.
4. Sign-in works through the official flow and the signed-in state is actually used for playback; otherwise document the limitation rather than claiming success.
5. Check stability and memory use on the 2 GB head unit.

## License
If any NewPipe or NewPipe Extractor source is copied or modified, preserve the applicable GPL notices and provide the corresponding source. A conceptual reimplementation of the Android overlay using platform APIs should not copy NewPipe source files.
