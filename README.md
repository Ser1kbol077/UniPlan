# UniPlan — Student Planner

<p align="center">
  <img src="app/src/main/res/drawable/uniplan_logo.png" alt="UniPlan — Планируй. Учись. Достигай." width="680">
</p>

**Plan. Study. Achieve.**

UniPlan is an offline-first Android study planner for students. It combines class schedules, tasks, exams, grades and personal study statistics in one pastel-themed interface.

## Features

- Weekly class schedule with time, classroom and teacher.
- Tasks with completion status, filters and progress tracking.
- Exam calendar, countdown and completion status.
- Grades on a 0–100 scale, subject averages and performance charts.
- Student profile and academic statistics.
- Local notifications and periodic study reminders via WorkManager (delivery time is managed by Android).
- Animated mascot, custom launcher icon and light/dark appearance.
- Partial Kazakh, Russian and English interface support.
- Local storage without a required internet connection.

## Download and try

- [Android APK — app-release.apk](https://github.com/Ser1kbol077/UniPlan/blob/master/app/release/app-release.apk) — open the file page and choose Download raw file. Requires Android 8.0 or later.
- [Web edition](https://ser1kbol077.github.io/UniPlan/) — available after GitHub Pages is enabled. This is a separate browser implementation with local browser storage, not an Android APK running in Chrome. It does not sync with the Android app or provide native reminders.

The repository is currently private; downloads and source access require repository permission until access is changed by the owner.

## Tech stack

| Area | Technology |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM, repositories, StateFlow |
| Persistence | Room, SharedPreferences |
| Background work | WorkManager |
| Build | Gradle Kotlin DSL, KSP |
| Android | minSdk 26, targetSdk 37, compileSdk 37 |
| Version | 1.0 (versionCode 1) |

## Project structure

```text
app/src/main/java/com/example/uniplan/
  data/local/       Room entities, DAOs and database
  repository/       Data repositories
  ui/viewmodel/     ViewModels
  ui/theme/         Compose themes
  UniPlan*Design.kt  Student-facing screens
  MainActivity.kt   Application entry
  WelcomeScreen.kt  Animated welcome screen
  Reminder*.kt      Background study reminders
app/src/main/res/   Images, icons and Android resources
docs/              Browser edition and GitHub Pages
```

## Build locally

1. Clone the repository: `git clone https://github.com/Ser1kbol077/UniPlan.git`
2. Open the project in Android Studio and install the SDK required by the Gradle configuration.
3. Sync Gradle and select an Android 8.0+ device or emulator.
4. Run the app, or build a debug APK with `./gradlew assembleDebug` (Windows: `gradlew.bat assembleDebug`).
5. For a release APK, use **Build → Generate Signed Bundle / APK** and your own signing key.

Keep signing keys and passwords outside version control. The project's Android data stays on the device; the web edition uses separate browser storage.

## Status and limitations

Version 1.0 includes the main planner features. The developer reported passing 53 manual emulator checks; this is not an independently verified automated test suite. Translation is partial. The grade average is an unweighted arithmetic mean, not an official GPA. The browser edition is a lightweight companion, with no synchronization or native notifications.

## Author

Serikbol · 2026 · UniPlan

No open-source license has been selected yet.
