# Flux Light — development build

Android/Kotlin application for Lotus Lantern-family BLE RGB controllers.

## Build

GitHub Actions builds the debug APK on every push to `main`. The Android Gradle project is in `FluxLight_v1/FluxLight`.

## Current development changes

- Adds a local 1024-point FFT analyzer with logarithmic spectral bands.
- Adds spectral-flux transient/onset estimation alongside the existing bass transient detector.
- Adds midrange activity and syllabic-envelope estimates for more responsive sustained-vocal/instrument passages. These estimates do **not** perform vocal source separation or phoneme recognition.
- Adds Vocal Flow and Concert AI music profiles.
- Adds a Developer console with live master intensity, event mix, attack/hold/decay, manual flash, a strobe capped at 3 Hz, and blackout.
- Keeps realtime audio analysis on-device; internet is not required for Music Sync or BLE control.

## Important hardware limitation

The app currently targets conventional RGB strip controllers: the strip changes as one zone. Individually addressable pixel effects require different hardware and a compatible protocol.

## Validation status

This source package has not yet been built on a full Android SDK toolchain in this environment. GitHub Actions is the intended build and compile check. Physical BLE and song-by-song behavior must be tested on the actual controller and phone.

## Internet and advanced analysis

Realtime capture, FFT, onset tracking, lighting decisions and BLE writes run locally. A network connection is not part of the realtime control loop, avoiding cloud latency and keeping raw audio on the phone. A future optional vocal-separation model could be downloaded once and then evaluated locally; cloud analysis should remain an opt-in feature for non-realtime tasks, not a requirement for the light show.

## First test pass

1. Install the Actions artifact on the Android phone.
2. Close Lotus Lantern while Flux Light is actively sending commands (both apps can still be used separately).
3. Start Music Sync and grant Android's playback-capture prompt.
4. Try the `Concert AI`, `Vocal Flow` and `Híbrido` profiles with varied tracks.
5. Open `Dev`, enable the event engine, then test attack/hold/decay and manual flash while music is running.
6. Keep strobe at or below the built-in 3 Hz cap. Stop if flashing is uncomfortable.
7. If a song behaves poorly, use Settings → Grabar 30 s → Compartir registro and send the CSV for analysis.
