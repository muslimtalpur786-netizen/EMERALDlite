# Emerald

[![Latest APK](https://img.shields.io/github/v/release/muslimtalpur786-netizen/EMERALDlite?label=download%20Android%20APK&color=1c9a70)](https://github.com/muslimtalpur786-netizen/EMERALDlite/releases/latest)

**Emerald is an offline-first haptic design workbench for Android.** Build a tactile rhythm cue by cue, feel it on real hardware, and hand the exact recipe to an engineer as JSON or ready-to-use Kotlin. No account, cloud, analytics, or network permission.

> **Get the app:** [Download Emerald for Android](https://github.com/muslimtalpur786-netizen/EMERALDlite/releases/latest/download/Emerald.apk) · Android 8.0+ (API 26)

## Why this exists

Haptics are hard to design from code alone and impossible to judge from a mockup. Emerald puts iteration on the device: adjust pulse intensity, duration, and spacing, audition a material-inspired sound reference, and inspect what the phone can actually play. Export the result instead of translating a vague “make it feel softer” handoff.

## In the studio

- **Author rhythms:** start from five useful patterns, select any cue on the timeline, tune it, add or remove cues, and preview the sequence.
- **Feel the hardware:** Android 11+ composition primitives and amplitude control are reported by the device inspector; recipe playback uses an amplitude waveform when available and a timing waveform otherwise.
- **Work with your team:** save recipes locally, share versioned JSON, import a recipe file, or copy a Kotlin snippet into your app.
- **Hear a reference:** pair the haptic with a procedural material tone; Glass, Water, Metal, and Paper profiles are synthesized locally.
- **Stay smooth on everyday phones:** the interface uses lightweight translucent surfaces and static gradients rather than blur or always-running animations.
- **Stay private:** recipes stay on-device unless you explicitly share or export them. The app requests only `VIBRATE`.

Haptic intensity varies significantly between motors and OEM tuning. Recipes preserve timing and requested amplitude; they cannot make different devices feel identical.

## Use the library

`:emerald-haptics` is a pure Android library with no Compose or app UI dependency. Add the module to an Android project, then declare the vibrator permission in the consuming app's manifest:

```kotlin
dependencies {
    implementation(project(":emerald-haptics"))
}
```

```xml
<uses-permission android:name="android.permission.VIBRATE" />
```

```kotlin
val haptics = HapticEngine(context)
val success = HapticRecipe(
    name = "Success",
    cues = listOf(
        HapticCue(durationMs = 28, gapAfterMs = 75, intensity = 150),
        HapticCue(durationMs = 52, gapAfterMs = 0, intensity = 230)
    )
)
haptics.play(success)
```

Recipes are validated, limited to 16 cues, and portable as JSON. The app's **Copy Kotlin** action emits the same recipe plus the playback call.

## Build from source

Requirements: JDK 17 and Android SDK platform/build tools 35.

```bash
git clone https://github.com/muslimtalpur786-netizen/EMERALDlite.git
cd EMERALDlite
./gradlew assembleDebug
```

Install `app/build/outputs/apk/debug/app-debug.apk` on an Android 8+ device. Android may ask you to allow APK installs from your file manager or browser.

Pushes and pull requests assemble the debug APK in GitHub Actions. A `v*` tag builds the APK and attaches it to a GitHub Release; the repository's download link always points at the latest release. Release signing can be configured with `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD`; never commit signing keys or passwords.

## Project map

| Path | Purpose |
| --- | --- |
| `:app` | Compose haptic editor, timeline, device inspector, local library, and import/export |
| `:emerald-haptics` | Reusable recipe model, JSON codec, capability probing, waveform/primitive playback, and procedural audio |
| `presets/` | Shareable starter recipes and audio-material parameters |
| `docs/recipe-format.md` | Recipe schema, constraints, and compatibility contract |

## Contributing

Small, reproducible improvements are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md) and add device reports using the template in [docs/device-notes.md](docs/device-notes.md). Please include Android version, device model, playback path, and the recipe tested; never include personal identifiers.

## License

MIT. See [LICENSE](LICENSE).
