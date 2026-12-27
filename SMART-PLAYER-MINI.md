# Smart Player Mini

A lightweight YouTube-focused floating video player build for Android 9 and newer.

## Build
Open the **Actions** tab and run **Build Smart Player Mini Universal APK**.

The workflow builds the NewPipe v0.29.3 playback/search application with:
- Application ID: `com.smartplayer.mini`
- Display name: `Smart Player Mini`
- Target SDK 28 for Android 9/10 compatibility
- ABI filters: `armeabi-v7a`, `arm64-v8a`, `x86`, `x86_64`
- Popup player as the default minimize-on-exit behavior

## Floating window
The app uses NewPipe's existing popup video player. Android may require the user to grant **Display over other apps** permission. Play a video, then leave the app; the configured behavior is to continue in the floating popup player.

## Important limitations
- This is not the official YouTube app and does not provide Google account sign-in or official YouTube account synchronization.
- The build artifact is a universal APK, but compatibility still depends on the head unit's Android build, CPU ABI, graphics drivers, and overlay permission behavior.
- ARMv6 is not included.
- Test on the target car head unit before relying on it while driving.

## Upstream
Based on NewPipe v0.29.3. NewPipe is licensed under GPL-3.0-or-later; see the upstream project and license notices.
