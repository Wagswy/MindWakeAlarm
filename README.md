# MindWake — Android Smart Alarm Clock

A modern Material 3 Android alarm clock built with **Kotlin** and **Jetpack Compose** that requires solving a **Math Problem** or **Retyping a Random Word** before the alarm will turn off.

## Highlights
- **Midnight Sunrise UI**: Dark-first Material 3 interface with a live digital clock hero, countdown to next alarm, and clean alarm cards.
- **Wake-Up Challenges**:
  - **Math Problem** (Easy, Medium, Hard — from addition/subtraction to multi-step expressions).
  - **Retype Word** (Easy, Medium, Hard — with live character-by-character match highlighting and anti-paste protection).
  - **Surprise Mix** (randomly picks Math or Word when the alarm fires) with 1–3 rounds.
- **Reliable Alarm Engine**: Uses `AlarmManager.setAlarmClock`, a foreground alarm service with looping alarm audio (`USAGE_ALARM`) + vibration, lock-screen full-screen wake-up activity, and `BOOT_COMPLETED` rescheduling.
- **Instant Preview**: Tap the play (`▶`) icon on any alarm card to test the full-screen ringing and challenge experience right away.

## How to Open & Run
1. Unzip `MindWakeAlarm-Android.zip`.
2. Open the `MindWakeAlarm` folder in **Android Studio** (Ladybug / 2024.2 or newer).
3. Wait for Gradle Sync to finish (uses Android Gradle Plugin 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, Compile SDK 35, Min SDK 26).
4. Run on an Android device or emulator (API 26+).
5. Grant **Notifications** and **Alarms & reminders** permission when prompted so alarms ring reliably in the background and on the lock screen.
