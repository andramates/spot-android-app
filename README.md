# Spot Android 1–3
Open spot-android in Android Studio. Gradle wrapper included; use JDK 25 and SDK 37 as for Android1. Start spot-android-server first (npm ci; npm run dev). Register a new account. Allow notifications and camera.
Android1: JWT, REST list/create/edit. Android2: DataStore, Room, WorkManager, connectivity, notifications. Android3: accelerometer shake triggers sync, animated cards/navigation/form, CameraX and gallery; photo saved locally per user and spot on Save. Offline read after login/load; save requires network. On emulator, Extended controls > Virtual sensors > Device Pose, shake or simulate acceleration; alternatively use the sync button. No map API key required.

Backend tests passed; Android compile and emulator execution were not possible in the generation environment (no Android SDK / Gradle distribution).
