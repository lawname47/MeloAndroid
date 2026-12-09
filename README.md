# Melo – Android Offline Music Player

Melo is a native Android starter project built with Kotlin, Jetpack Compose and AndroidX Media3.

## Current starter features
- Dark Compose interface
- Home, Library and Add Music navigation
- Import multiple local audio files using Android's file picker
- Local playback through Media3 ExoPlayer
- Mini-player controls while the app is open

## Important current limitations
This is an initial MVP scaffold, not the complete feature list yet.
- Playlist persistence, Room database, folder scanning, background MediaSession playback, artwork extraction, search and authorized URL downloads are not implemented yet.
- Imported tracks are held in app memory for this starter version.
- No YouTube Music extraction or DRM circumvention is included.

## Build APK in GitHub Actions
1. Create a new GitHub repository.
2. Upload the contents of this project.
3. Open the Actions tab.
4. Run the workflow named `Build Android APK`.
5. When it finishes, download the `melo-debug-apk` artifact from the workflow run.

The APK is a debug build suitable for personal testing. For public distribution, create a signed release build.

## Local build
Requires JDK 17 and Gradle 8.11.1:
`gradle assembleDebug`

APK output:
`app/build/outputs/apk/debug/app-debug.apk`
