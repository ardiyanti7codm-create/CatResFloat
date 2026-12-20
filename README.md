# CatRes Float (Android source)

Minimal Android Java app with an overlay panel for changing Android display resolution and density through `su -c wm size` and `su -c wm density`.

## Build
- Android Studio / Gradle with Android SDK Platform 35
- JDK 17
- Open project folder, sync Gradle, then Build > Build APK(s)

## Use
1. Install APK and open CatRes Float.
2. Grant "Display over other apps" permission.
3. Open the panel. Root prompt should appear; grant it to the app.
4. Enter resolution width/height and DPI, then Apply.
5. Restore Original returns to values captured when the floating service started.

## Important
- Root access is required.
- This is a starter project, not a tested release APK.
- Restore stores the effective `wm size` and `wm density` values captured on service start. If Android reports no override, the app may need a device-specific enhancement to capture physical defaults reliably.
- The overlay may be blocked/hidden by some games or Android versions.
