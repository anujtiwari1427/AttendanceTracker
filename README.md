# [Download AttendanceTracker.apk](https://github.com/anujtiwari1427/AttendanceTracker/releases/download/android-latest/AttendanceTracker.apk)

Android 6.0+ · Direct APK · [Build history](https://github.com/anujtiwari1427/AttendanceTracker/actions/workflows/android.yml)

This is a debug build. Signing keys may change between builds. If Android refuses an update, back up your records before removing any installed copy. Uninstalling erases local data.

## Take attendance

Add students under **Students**, then open **Mark** to select a date and class. Late arrivals count as present. Unmarked days are excluded. Set the attendance target under **Settings**.

## Reports and backups

**Insights** exports monthly PDF, Excel and CSV reports for the current class and search filters. **Settings** saves the full roster, history and target to an unencrypted JSON file. Store it privately. Restoring replaces all local records after confirmation. The file limit is 20 MB.

## Build

Use JDK 17, Gradle 8.9 and Android SDK 35. Run `gradle assembleDebug` for a local build. The APK is in `app/build/outputs/apk/debug/`.
