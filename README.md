# Spot Android 1–3

Open the repository in Android Studio. Use the included Gradle wrapper, JDK 25 and SDK 37. Start the server first (`npm ci`, `npm run dev`); the emulator uses 10.0.2.2:3001. Merge the corresponding backend change first. Log into your existing account (the first registered account owns legacy unassigned spots). Allow notifications and camera.

- Android 1: JWT, REST list with pagination, create/edit, search and favorites. Each account sees its own spots.
- Android 2: DataStore, Room (non-destructive migration 1→2), background synchronization, network status and notifications. Create/edit even offline; pending items are stored locally with stable IDs. WorkManager retries when connected. 
- Android 3: Shake accelerometer with visible feedback, animated network status and filters, card and photo animations, navigation transitions, CameraX and gallery. Photographs stay local and are stored per account and spot.

Demo: load spots online, enable Airplane Mode (SPOT treats it as offline, even if Wi-Fi stays active), edit or create a spot, save, verify Pending sync in list, restart app, disable Airplane Mode, reconnect, wait for synchronization notification and verify backend. Test filters and photos. For shake use a physical device or emulator virtual sensors. No map API key required.

Backend integration tests passed. Android compile and emulator execution were not possible in the generation environment (no Android SDK).
