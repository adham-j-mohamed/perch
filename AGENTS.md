# Perch: notes for people and coding agents

## Setup, build and test
1. Once per machine: `./scripts/setup-toolchain.sh` installs JDK 17 and the Android SDK into
   `${PERCH_TOOLCHAIN:-$HOME/.local/share/perch-toolchain}`.
2. Build: `./scripts/build.sh` (runs `./gradlew assembleDebug`).
3. Test: `./gradlew test --console=plain`.
4. CI: GitHub Actions runs `./gradlew test assembleDebug` on every pull request; a failing `test` check blocks merges.

`./gradlew` finds the toolchain by itself when `JAVA_HOME` / `ANDROID_HOME` are not set, so no exports are needed.
`gradlew` is the official Gradle wrapper plus a toolchain fallback block at the top; keep that block if the wrapper is regenerated.

## Coding rules
1. No INTERNET permission in the Android manifest except for Power mode, which needs it for the local connection to the device's own adbd on 127.0.0.1. No other network code.
2. All UI text is English and lives in `res/values/strings.xml`.
3. Parsers and core logic are pure Kotlin with unit tests in `app/src/test/kotlin`.

## For agents
- Work on the branch you were given; never push to `main` (it is protected: a PR and a green `ronja/review`
  status are required).
- Do not modify files outside this repository. Do not run sudo.

## Tests and README

1. Every PR that adds or changes logic adds or updates unit tests in `app/src/test/kotlin`, in the same PR.
2. Keep Android API calls behind thin wrappers and test the pure Kotlin logic (parsers, formatters, decision functions). Android classes such as `Intent`, `Uri`, `Log` and `Context` throw in local unit tests, so do not use them in tested code.
3. Run `./gradlew test --console=plain` before pushing.
4. A bug fix includes a test that fails without the fix.
5. A PR without tests for new logic gets `changes needed` in review.
6. Every PR that changes features, permissions, setup, build or install steps updates `README.md` in the same PR. The README describes the current state of `main`.
7. Acceptance criteria marked `(manual)` and test-plan items marked "Manual" are checked by Adde on a device after merge. Agents do not run them and reviewers do not count them as unmet.
8. Agents never create tags, GitHub Releases or signing keys (see the release rule if present).

- Release (Adde only): `scripts/release.sh <version>`. Agents may run only `scripts/release.sh --dry-run <version>` with `PERCH_KEYSTORE_DIR` set to a temporary directory, and must never create a tag, a GitHub Release or a real keystore.
