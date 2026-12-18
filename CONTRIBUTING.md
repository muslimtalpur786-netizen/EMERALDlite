# Contributing

Thanks for helping make Android haptics easier to design and ship.

## Good first contributions

- Add a well-tested starter rhythm with a clear use case.
- Improve timeline accessibility, small-screen layout, or device-inspector clarity.
- Test recipes on a real device and add an anonymous report to `docs/device-notes.md`.
- Improve library examples or the recipe compatibility documentation.

## Before opening a pull request

1. Keep changes Kotlin-first and preserve the `:emerald-haptics` module's independence from Compose.
2. Do not add analytics, accounts, network calls, or network permissions.
3. Keep haptic recipes bounded and validate imported data.
4. Run `./gradlew assembleDebug` with JDK 17 and Android SDK 35.
5. Describe the device/API level used for hardware-dependent changes; emulators cannot validate physical haptics.

Please avoid sharing private device identifiers, personal data, signing keys, or passwords in commits and reports. All contributions are under the repository's MIT license.
