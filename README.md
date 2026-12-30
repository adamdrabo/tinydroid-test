# Egg Timer

A one-screen egg timer built with Kotlin and Jetpack Compose. Its purpose is to try out [Tinydroid](https://github.com/zhinea/tinydroid) with a real app.

## Features

- Three cooking levels: soft (3 min), medium (6 min) and hard (10 min), counted from boiling water
- Tap the yolk to start or pause, and reset at any time
- The dial empties and the yolk changes color as the egg cooks
- A sound plays when the egg is ready
- Light and dark themes, portrait and landscape

## Run it

Open the project in Android Studio, select a device and press **Run**.

To use Tinydroid as the device, start it with `--adb`, then run:

```bash
~/Library/Android/sdk/platform-tools/adb connect localhost:5555
```

Unit tests:

```bash
./gradlew testDebugUnitTest
```

## Tinydroid checklist

| # | Action | Expected result |
|---|---|---|
| 1 | Press Run in Android Studio | The app installs and opens |
| 2 | Compare the screen with the regular emulator | Same egg shape, shadow, text and dial |
| 3 | Select each cooking level | The time shows 03:00, 06:00 and 10:00 |
| 4 | Start a 3 min egg next to a phone stopwatch | Less than 1 second of difference at the end |
| 5 | Pause for 30 seconds, then resume | The time continues where it stopped |
| 6 | Rotate the device while the timer runs | The countdown continues |
| 7 | Let the timer finish | The sound plays and the final message appears |
| 8 | Go to the home screen, then come back | Write down what happens to the timer |
| 9 | Read the memory used by both emulators | Write down both numbers |

## Known limits

- The timer only works reliably while the app is open. There is no notification or background alarm.
- Android 8.0 (API 26) or newer is required.
