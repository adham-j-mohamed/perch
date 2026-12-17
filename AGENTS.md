# Perch: notes for people and coding agents

## Setup, build and test
1. Once per machine: `./scripts/setup-toolchain.sh` installs JDK 17 and the Android SDK into
   `${PERCH_TOOLCHAIN:-$HOME/.local/share/perch-toolchain}`.
2. Build: `./scripts/build.sh` (runs `./gradlew assembleDebug`).
3. Test: `./gradlew test --console=plain`.

`./gradlew` finds the toolchain by itself when `JAVA_HOME` / `ANDROID_HOME` are not set, so no exports are needed.
If you replace `gradlew` (for example with the official Gradle wrapper), keep that fallback.

## Coding rules
1. No INTERNET permission in the Android manifest. Do not add `android.permission.INTERNET`.
2. All UI text is English and lives in `res/values/strings.xml`.
3. Parsers and core logic are pure Kotlin with unit tests in `app/src/test/kotlin`.

## For agents
- Work on the branch you were given; never push to `main` (it is protected: a PR and a green `ronja/review`
  status are required).
- Do not modify files outside this repository. Do not run sudo.
