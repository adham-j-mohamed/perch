Lead with the next action: to set up the toolchain, run:

1. ./scripts/setup-toolchain.sh
2. ./scripts/build.sh

Project rules for people and coding agents:
- Build: scripts/build.sh (uses ./gradlew assembleDebug)
- Test: ./gradlew test
- Setup: scripts/setup-toolchain.sh installs JDK 17 and Android SDK command-line tools into ${PERCH_TOOLCHAIN:-$HOME/.local/share/perch-toolchain}

Coding rules:
1. No INTERNET permission in the Android manifest. Do not add android.permission.INTERNET.
2. All UI text must be English and placed in res/values/strings.xml.
3. Parsers and core logic must be written in pure Kotlin and covered by unit tests in app/src/test/kotlin.

Notes for agents:
- Do not modify files outside this repository.
- Do not run sudo.
- Before making changes, create a branch named ronja/1-gradle-project-skeleton-and-toolchain-sc (this branch was used to implement the initial skeleton).
