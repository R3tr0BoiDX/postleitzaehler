# Postleitzähler

Offline Android app for staff to count visitors' ZIP codes. It stores one count per ZIP code and day, nothing else. Android 11 and up.

## Install

Connect the phone with USB debugging enabled:

```sh
adb install -r release/postleitzaehler-1.1.0.apk
```

`-r` updates an existing installation and keeps its data. Exception: 1.0.0 stored its data in a different format, so uninstall it first. That deletes its counts.

## Build and test

```sh
./gradlew assembleRelease            # app/build/outputs/apk/release/app-release.apk
./gradlew connectedDebugAndroidTest  # tests, need an emulator or phone
```

The test emulators are called `plz37` (Android 17) and `plz30` (Android 11):

```sh
~/Android/Sdk/emulator/emulator -avd plz37
```

Raise `versionCode` and `versionName` in `app/build.gradle.kts` before each new release.

## Languages

The app follows the phone's language: German on German phones, English on all others. To add one:

1. Copy `app/src/main/res/values/strings.xml` to `values-<code>/strings.xml`, drop `app_name` and translate the rest.
2. Add the code to `localeFilters` in `app/build.gradle.kts`.

Stored data and the CSV export (`zip;date;count`, with `abroad` for visitors from outside Germany) are the same in every language.

## Signing key

Deliberately not in the repo. **Back up both:**

- `~/.android/postleitzaehler.jks`
- `postleitzaehlerStorePassword` in `~/.gradle/gradle.properties`

Without them the app can't be updated, only reinstalled, which deletes the counts on the phone.

Icons: [Material Symbols](https://github.com/google/material-design-icons), Apache 2.0.
