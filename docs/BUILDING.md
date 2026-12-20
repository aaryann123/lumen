# Building

| | |
|---|---|
| JDK | 21 (`brew install openjdk@21`, or Android Studio's bundled JDK) |
| Android SDK | platform 37, build-tools, platform-tools |
| Gradle | wrapper included (`./gradlew`) |
| Node | optional, only for the `npm run` shortcuts |

```bash
echo "sdk.dir=/path/to/android/sdk" > local.properties   # gitignored
export JAVA_HOME=/path/to/jdk-21                            # the npm scripts default to Homebrew's openjdk@21
npm run dev        # ./gradlew :app:installRelease (every connected device)
npm run apk        # writes Lumen.apk (gitignored)
npm test           # ./gradlew :app:testDebugUnitTest
```

The release build is minified, shrinks resources, and is signed with your debug key.

## Changing the look

Type sizes live in `ClockWidget`'s `draw()`; the shared margin is `PAD` in `Slot.kt`; the cloud's thickness,
blur and opacity are in `shadeOf`. Text is always white.
