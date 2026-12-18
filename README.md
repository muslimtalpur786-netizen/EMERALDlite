# Emerald Lite

[⬇️ **Download Emerald Lite v1.2.0 for Android**](https://github.com/muslimtalpur786-netizen/EMERALDlite/releases/latest/download/EmeraldLite-v1.2.0.apk)

**Emerald Lite v1.2.0** is an open-source Android playground for expressive haptics, procedural sound, and spring-driven touch. Drag the orb, tune four material parameters, and explore Glass, Water, Metal, and Paper profiles. Magnetic Detents adds a tactile snapping grid.

The project is Kotlin-only and uses Jetpack Compose, Material 3, and a reusable Android haptics library. It requires Android 8.0 (API 26) or newer. Effects are synthesized at runtime and are artistic interpretations rather than physical-material simulations.

## Modules

- `:emerald-haptics` is a UI-independent Android library with haptic capability probing, waveform and primitive playback, material profiles, and a lightweight procedural `AudioTrack` synthesizer. It has no Compose dependency.
- `:app` is the full-screen Compose playground and depends on `:emerald-haptics`.

To reuse the library from another module in this repository:

```kotlin
dependencies {
    implementation(project(":emerald-haptics"))
}
```

In an app that uses the library, declare `android.permission.VIBRATE`, then create `HapticEngine(context)` and `ProceduralAudioEngine()` as appropriate for your lifecycle. No network permissions, analytics, accounts, or network calls are used.

## Build

Install JDK 17 and Android SDK platform/build tools 35, then run:

```bash
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. CI builds this APK for pushes and pull requests.

### Release signing

Release signing is optional for local builds. Set `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` in the build environment; the release signing configuration is enabled only when all four are present. For CI publishing, store the values as protected repository or environment secrets and expose them to the Gradle build step. Do not commit the keystore or credentials.

## Hardware variance

Haptics differ by motor, Android version, system settings, case, and manufacturer tuning. Android 11+ devices can provide composition primitives; other devices use amplitude or timing waveform fallbacks. Audio depends on media volume and device output. The capability inspector reports the path available on the current device.

## Demo

> **20-second demo video with internal audio:** add a hosted preview here when one is available.

## License

MIT. See [LICENSE](LICENSE).
