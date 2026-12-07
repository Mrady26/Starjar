# Building Star Jar APK

## Prerequisites

1. **Install Android Studio** (latest stable version)
2. Open this `StarJar` folder in Android Studio
3. Let Gradle sync (it will create the Gradle wrapper if missing)

## Building the Release APK

### Option 1: Android Studio UI
1. Open **Build** menu → **Build Bundle(s) / APK(s)** → **Build APK(s)**
2. The APK will be generated at:
   ```
   app/build/outputs/apk/debug/app-debug.apk
   ```
   or release:
   ```
   app/build/outputs/apk/release/app-release.apk
   ```

### Option 2: Command Line (from project root)
```bash
./gradlew assembleDebug
# OR for release:
./gradlew assembleRelease
# APKs found in:
app/build/outputs/apk/
```

## Important Notes

- **First build may fail** with version/tweak errors - this is normal per the README
- The code was written without being compiled, so expect minor fixes on first sync
- Library versions are fixed numbers in the Gradle files - update to latest stable if needed
- The app has **no INTERNET permission** - it's fully offline

## Running Tests

```bash
./gradlew testDebugUnitTest
# Or from Android Studio: right-click test file → Run
```

## Recent Changes (in this commit)

- Stars deducted at **Approve** time (not at Mark as bought)
- Parent can **Cancel** approved orders to return stars
- Adventure bear reflects **current balance** (earned - spent)
- Child can **reuse stars** by cancelling approved purchases