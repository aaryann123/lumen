# Lumen

A minimal clock widget for your Android lock screen and home screen: one quiet line, "3:44 · saturday".
Everything is drawn on the phone; Lumen has no network permission.

## What it does

- **One line.** The time and the day in Montserrat Regular, nothing else.
- **Right the moment you look.** It redraws on the minute with a non-waking alarm, so it never wakes the phone.
- **Readable on any wallpaper.** White text over a soft dark cloud: the same text thickened and blurred, which
  hugs the words where a rectangle read as a grey box.
- **Never scaled.** Rendered to a bitmap sized exactly to the widget slot.

## Quick start

Requirements: JDK 21, the Android SDK (compileSdk 37), a phone on Android 12 or later with USB debugging on.

```bash
git clone https://github.com/aaryann123/lumen && cd lumen
echo "sdk.dir=$ANDROID_HOME" > local.properties
npm run dev        # ./gradlew :app:installRelease
```

Lock screen: long-press it, **Edit**, **Widgets**, **Lumen Clock**. Home screen: long-press, **Widgets**,
**Lumen**. No cable: `npm run apk` writes `Lumen.apk`.

## Requirements

| | |
|---|---|
| Phone | Android 12+ (minSdk 31), tested on a Galaxy Z Fold 7 and the Pixel Fold emulator |
| Build | JDK 21, Android Gradle Plugin 9.4, Jetpack Compose for the app screen |
| Permission | `USE_EXACT_ALARM`, for the minute tick |
| Signing | The release build uses the debug key, so it installs without a keystore |

## How it's organised

```
app/src/main/java/app/lumen/
  ClockWidget.kt   the word clock and its minute alarm
  Slot.kt          sizing art to a widget slot, the white ink and its dark cloud
  MainActivity.kt  the clock full screen, and how to add the widget
docs/              ARCHITECTURE.md, BUILDING.md
```

## Contributing

Pull requests are welcome. `npm test` runs the unit tests (the clock line).

## Credits and licence

Lumen is MIT licensed, see [LICENSE](LICENSE).
[Montserrat](https://github.com/JulietaUla/Montserrat) by Julieta Ulanovsky and contributors, SIL Open Font
License 1.1 ([licenses/OFL.txt](licenses/OFL.txt)). The look follows the Desaturate lock-screen style; no assets
from it are used.
