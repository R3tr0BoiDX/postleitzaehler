# Postleitzähler

Offline-Android-App, mit der Mitarbeitende die Postleitzahlen von Besuchern zählen. Pro PLZ und Tag wird nur eine Anzahl gespeichert, sonst nichts. Ab Android 11.

## Installieren

Handy mit aktiviertem USB-Debugging anschließen:

```sh
adb install -r release/postleitzaehler-1.0.0.apk
```

`-r` aktualisiert eine vorhandene Installation, die Daten bleiben erhalten.

## Bauen und testen

```sh
./gradlew assembleRelease            # app/build/outputs/apk/release/app-release.apk
./gradlew connectedDebugAndroidTest  # Tests, braucht Emulator oder Handy
```

Der Test-Emulator heißt `plz37` (Android 17), für Android 11 gibt es `plz30`:

```sh
~/Android/Sdk/emulator/emulator -avd plz37
```

Vor einer neuen Version `versionCode` und `versionName` in `app/build.gradle.kts` erhöhen.

## Signaturschlüssel

Liegt absichtlich nicht im Repo. **Bitte beides sichern:**

- `~/.android/postleitzaehler.jks`
- `postleitzaehlerStorePassword` in `~/.gradle/gradle.properties`

Ohne den Schlüssel lässt sich die App nicht mehr aktualisieren, nur neu installieren. Dabei gehen die Daten auf dem Handy verloren.

Icons: [Material Symbols](https://github.com/google/material-design-icons), Apache 2.0.
