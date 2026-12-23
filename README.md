<!-- Generated from readme.yml by LukeNeedham/ci-workflows (docs/readme.md). Edit readme.yml, not this file. -->
<p align="center">
  <img src="app-icon.png" width="128" alt="Gym icon">
</p>

# Gym

A workout tracker that tells you which sets to do today, and remembers the weights for you.

## Description

Gym is a personal workout tracker. You build a plan out of workouts (push, pull, legs) and give each workout its exercises with
the sets, the reps and, if you like, a starting weight. Each exercise can also hold instructions, such as the angle of the bench,
the form to keep or the height of the cable, which you can write down and change at any time, also in the middle of a workout.

At the gym you tap the workout tab at the bottom of the app, pick the workout and the app walks you through it, one set after the other. The workout stays in that tab while you look around the rest of the app, and it is saved after every set, so you never lose your progress. The weight is filled in from the last
time you did the exercise, so you only change it when it changes. The finished workout is saved, shown on a calendar in the colour
of its workout, and charted per exercise so that you can see your weights and reps going up.

## Screenshots

<img src="docs/screenshots/01-HomePage.png" width="240" alt="Home Page">
<img src="docs/screenshots/02-WorkoutSheet.png" width="240" alt="Workout Sheet">
<img src="docs/screenshots/03-CalendarPage.png" width="240" alt="Calendar Page">
<img src="docs/screenshots/04-ProgressPage.png" width="240" alt="Progress Page">
<img src="docs/screenshots/05-PlanPage.png" width="240" alt="Plan Page">
<img src="docs/screenshots/06-EditDayPage.png" width="240" alt="Edit Day Page">
<img src="docs/screenshots/07-SettingsPage.png" width="240" alt="Settings Page">

## Getting started as a user

1. Install the latest build from the [AppHub](https://www.lukeneedham.com/apphub) app, or download the APK from the [Releases](https://github.com/LukeNeedham/Gym/releases) page.

Requires Android 6.0 (API 23) or newer.

## Getting started as a developer

Requirements: JDK 17 and the Android SDK (platform 36), for example through Android Studio.

```
git clone https://github.com/LukeNeedham/Gym.git
cd Gym
./gradlew assembleDebug    # the APK is in app/build/outputs/apk/debug/
./gradlew test             # unit tests
```

Every pull request is built by CI, which comments on it with a link to install the APK.

Like all my apps, it follows the shared architecture and conventions (single activity, Jetpack Compose, Navigation 3, MVVM with every page split into a `Page` and a `PageContent`, Koin): see [ci-workflows](https://github.com/LukeNeedham/ci-workflows/blob/main/docs/new-app.md).

## Wishlist

What is wanted next is in the [wishlist](https://github.com/LukeNeedham/Gym/tree/main/wishlist), one Markdown file per idea.

## License

All rights reserved. See [LICENSE](LICENSE).
