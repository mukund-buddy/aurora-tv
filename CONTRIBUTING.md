# Contributing to Aurora TV

Thank you for your interest in improving **Aurora TV**! Every bug report, device compatibility note, D-pad UX improvement, and PR helps make Android TV launchers faster and cleaner on real living-room hardware.

## Ways to Contribute
- **Report TV compatibility issues** (Android version, API level, resolution/DPI, RAM, OEM launcher behavior).
- **Fix D-pad focus & remote navigation edge cases** — never assume touchscreen or mouse input.
- **Optimize memory & startup performance** — target 1 GB RAM / 32-bit ARM Android TV devices cleanly.
- **Improve translations, accessibility, or documentation.**

## Development Setup
1. Fork the repository and clone your fork.
2. Ensure you have **JDK 17** and **Android SDK Platform 35** (`platforms;android-35`, `build-tools;35.0.0`).
3. Create your own `local.properties` (git-ignored) with `sdk.dir=/path/to/Android/Sdk`.
4. Build and run unit tests:
   ```bash
   ./gradlew testDebugUnitTest assembleDebug
   ```

## Coding Guidelines
- **Language & UI:** Kotlin, Jetpack Compose, Material 3, MVVM + Repository pattern, DataStore persistence.
- **Android TV first:** Every interactive element must be reachable via D-pad (`Up`/`Down`/`Left`/`Right`), respond to `OK`/`Enter`, support `Back` cleanly, and never trap or leak focus behind modal overlays.
- **No fake telemetry:** Only display hardware/system metrics that Android genuinely exposes (never fabricate CPU% or watch history).
- **Minimal permissions:** Avoid adding unnecessary permissions or requesting `QUERY_ALL_PACKAGES` unless clearly justified and optional.
- **Lightweight assets:** Keep built-in wallpapers compressed 16:9 JPEGs so APK size and RAM stay low.
- **No personal data or secrets:** Never commit `local.properties`, keystores, personal photos, Wi-Fi SSIDs, local IPs, or prebuilt `.apk` binaries.

## Pull Request Checklist
- [ ] `./gradlew testDebugUnitTest assembleDebug` passes with zero errors.
- [ ] Changes respect Android TV 720p, 1080p, and 4K scaling (`16:9` banners preserved).
- [ ] D-pad navigation verified on an emulator or real TV (mention which device in the PR description).
- [ ] No hardcoded secrets, personal files, or unrequested third-party trackers.
- [ ] Documentation updated if user-facing behavior or settings changed.
