# NOVA Phone Manager (Android 15 / POCO M6 Pro 5G)

Lightweight, offline-first Android Phone Manager built with Kotlin, Jetpack Compose, Material 3, Room, DataStore, and WorkManager.

## Build Instructions
1. Open the `NovaPhoneManager` folder in Android Studio (Ladybug 2024.2+ with JDK 17 and Android SDK 35).
2. Let Gradle sync automatically.
3. Build Debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
4. Install on POCO M6 Pro 5G via ADB:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
