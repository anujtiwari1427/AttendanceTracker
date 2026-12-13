# Attendance Tracker
Open this folder in Android Studio (Ladybug or newer). Install Android SDK 35 and use JDK 17. Allow Gradle sync to download dependencies. Select Build > Build Bundle(s) / APK(s) > Build APK(s) (menu wording varies). The debug APK is app/build/outputs/apk/debug/app-debug.apk. For distribution use Generate Signed App Bundle or APK.

Native Java, Android 6.0+, no runtime internet permission. Records save automatically in app-private preferences. Late counts as present; unmarked days are excluded. Removing a student deletes their history. Uninstalling clears data. CSV export uses Android's document picker. No login, cloud sync, or backup. Source only; build and device testing have not been performed because SDK/Gradle are unavailable. Android Studio must supply Gradle 8.9 for AGP 8.7.3; no Gradle wrapper binary is bundled.
# AttendanceTracker
