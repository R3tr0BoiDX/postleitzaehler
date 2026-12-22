<p align="center">
  <img src="fastlane/metadata/android/en-US/images/icon.png" width="128" alt="Postleitzähler app icon: a white map pin on a blue circle">
</p>

<h1 align="center">Postleitzähler</h1>

<p align="center">Find out where your visitors come from, five digits at a time.</p>

<p align="center">
  <a href="https://github.com/R3tr0BoiDX/postleitzaehler/releases/latest"><img src="https://img.shields.io/github/v/release/R3tr0BoiDX/postleitzaehler?color=00629d" alt="Latest release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0--or--later-00629d" alt="License: GPL-3.0-or-later"></a>
  <img src="https://img.shields.io/badge/Android-11%2B-3ddc84?logo=android&logoColor=white" alt="Android 11 or newer">
  <img src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7f52ff?logo=kotlin&logoColor=white" alt="Kotlin and Jetpack Compose">
  <img src="https://img.shields.io/badge/internet%20permission-nope-a5dcae" alt="Internet permission: nope">
</p>

| Typing | Counted | The list | The list at night |
| :---: | :---: | :---: | :---: |
| <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="200" alt="Numpad with three of five digits entered"> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="200" alt="Message saying 50667 counted, with an Undo button"> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="200" alt="List of ZIP codes with their counts and a total of 187 visitors"> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" width="200" alt="The same list in dark mode"> |

## What is this?

If you run a shop, a museum or a stall at a fair, you may want to know how far people travel to see you. The classic method is to ask for their ZIP code and make a mark on a sheet of paper, which somebody has to type up later.

Postleitzähler replaces the sheet of paper. You type five digits, press Enter, and the phone is ready for the next person.

The name is a pun. *Postleitzahl* is German for ZIP code and a *Zähler* is a counter. German has a reputation for having a word for everything, but this one had to be made up.

## What it can do

- Count German ZIP codes on a numpad with very large keys. Enter only works once all five digits are there.
- Count visitors from other countries with a single "Abroad" button.
- Undo the last entry, for when 50667 turns out to be 50676.
- List all ZIP codes with their totals, sorted by code or by count.
- Export everything as a CSV file through Android's share menu.
- Follow your phone's colours, dark mode and language (English and German).

## What it stores

One number per ZIP code and day. The app doesn't record names or times, and it can't tell two visitors from 50667 apart.

It has no internet permission and is excluded from Android's cloud backup, so the counts stay on your phone until you export them. The flip side is that a lost phone takes everything since your last export with it.

The export looks like this:

```csv
zip;date;count
01067;2026-12-21;2
50667;2026-12-21;17
abroad;2026-12-21;3
```

## Install

Download the APK from the [latest release](https://github.com/R3tr0BoiDX/postleitzaehler/releases/latest) and open it on a phone with Android 11 or newer. If you prefer a cable, enable USB debugging and run:

```sh
adb install -r postleitzaehler-1.1.0.apk
```

For automatic updates, add `https://github.com/R3tr0BoiDX/postleitzaehler` to [Obtainium](https://github.com/ImranR98/Obtainium). It installs the app straight from the GitHub releases and tells you when there is a new one.

## FAQ

### Why does Excel turn 01067 into 1067?

Excel thinks it's a number and tidies up the zero. Import the file with the `zip` column set to text and Dresden gets its zero back.

### Can I enter Austrian or Dutch codes?

No, those visitors go under "Abroad". Accepting four digits would also accept every German code with a digit missing.

### Does it check whether a ZIP code exists?

No. If you insist on 00000, it will count 00000.

### Can several phones count together?

Each phone keeps its own list. Export them all and add up the CSV files.

### Is "Postleitzähler" a real word?

It is now.

## Build it yourself

You need JDK 21 and the Android SDK with platform 37.2. Tell Gradle where the SDK is, either through `ANDROID_HOME` or `sdk.dir` in `local.properties`, then:

```sh
./gradlew assembleDebug              # app/build/outputs/apk/debug/app-debug.apk
./gradlew connectedDebugAndroidTest  # tests, need an emulator or phone
```

Run the tests on an emulator. They uninstall the app from every connected device when they finish, including the phone with your real counts on it.

`./gradlew assembleRelease` gives you an unsigned APK. To sign it, put a key with the alias `release` in `~/.android/postleitzaehler.jks` and its password in `~/.gradle/gradle.properties` as `postleitzaehlerStorePassword`.

The code is small: [`Db.kt`](app/src/main/java/r3tr0boidx/postleitzaehler/Db.kt) does the counting in SQLite, [`MainActivity.kt`](app/src/main/java/r3tr0boidx/postleitzaehler/MainActivity.kt) has the two screens and [`Theme.kt`](app/src/main/java/r3tr0boidx/postleitzaehler/Theme.kt) the colours.

## Wanna help?

Bug reports and pull requests are welcome. Commits follow [Conventional Commits](https://www.conventionalcommits.org/).

Translations are the easiest way in:

1. Copy `app/src/main/res/values/strings.xml` to `values-<code>/strings.xml`, remove `app_name` and translate the rest.
2. Add the language code to `localeFilters` in `app/build.gradle.kts`.

## Auf Deutsch

Postleitzähler ist eine Strichliste für Postleitzahlen: fünf Ziffern tippen, Eingabe, fertig. Die App zählt pro PLZ und Tag, wie viele Besucher da waren, und exportiert das Ergebnis als CSV. Sie läuft ab Android 11, hat keine Internetberechtigung und spricht Deutsch, sobald dein Handy es tut.

## License

Copyright (C) 2026 Mirco Janisch

Postleitzähler is free software under the [GNU General Public License](LICENSE), version 3 or any later version. The icons are [Material Symbols](https://github.com/google/material-design-icons) by Google, under the Apache License 2.0.
