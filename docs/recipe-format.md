# Haptic recipe format

Emerald recipes are JSON documents designed to be small enough to paste into an issue, share in chat, or commit beside UI code. The app exports and imports this format offline.

```json
{
  "schemaVersion": 1,
  "name": "Success",
  "cues": [
    { "durationMs": 28, "gapAfterMs": 75, "intensity": 150 },
    { "durationMs": 52, "gapAfterMs": 0, "intensity": 230 }
  ]
}
```

| Field | Type | Constraints | Meaning |
| --- | --- | --- | --- |
| `schemaVersion` | integer | `1` | Format version; unsupported versions are rejected |
| `name` | string | 1–40 non-whitespace characters | Human-readable pattern name |
| `cues` | array | 1–16 entries | Ordered haptic pulses |
| `durationMs` | integer | 8–1600 | Pulse duration |
| `gapAfterMs` | integer | 0–1000 | Silent time after this pulse |
| `intensity` | integer | 0–255 | Requested waveform amplitude on amplitude-controllable motors |

On devices without amplitude control, the Android waveform fallback preserves pulse timing but the motor chooses its own strength. OEM firmware, motor type, system settings, and device cases change perceived intensity. Recipes describe intent; they are not a guarantee of identical sensation across phones.

In Kotlin:

```kotlin
val recipe = HapticRecipe.fromJson(jsonString)
HapticEngine(context).play(recipe)
```

`HapticRecipe.toJson()` produces the portable document. `toKotlinSnippet()` returns a ready-to-copy model declaration and playback call. The module validates all constraints at construction and import time.
