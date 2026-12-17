#!/usr/bin/env bash
# Minimal gradlew replacement that downloads Gradle 8.9 binary distribution to .gradle/gradle-8.9
set -euo pipefail
ROOT_DIR=$(cd "$(dirname "$0")" && pwd)

# Use the shared toolchain from scripts/setup-toolchain.sh when JAVA_HOME / ANDROID_HOME are not set,
# so `./gradlew test` works in any clone or worktree without extra setup.
TOOLCHAIN_DIR="${PERCH_TOOLCHAIN:-$HOME/.local/share/perch-toolchain}"
if [[ -z "${JAVA_HOME:-}" && -d "$TOOLCHAIN_DIR/jdk" ]]; then
  export JAVA_HOME="$TOOLCHAIN_DIR/jdk"
  export PATH="$JAVA_HOME/bin:$PATH"
fi
if [[ -z "${ANDROID_HOME:-}" && -d "$TOOLCHAIN_DIR/sdk" ]]; then
  export ANDROID_HOME="$TOOLCHAIN_DIR/sdk"
  export ANDROID_SDK_ROOT="$TOOLCHAIN_DIR/sdk"
fi
GRADLE_VERSION="8.9"
DIST_DIR="$ROOT_DIR/.gradle/gradle-$GRADLE_VERSION"
DIST_BIN="$DIST_DIR/bin/gradle"

if [[ ! -x "$DIST_BIN" ]]; then
  echo "Gradle $GRADLE_VERSION not found, downloading..."
  mkdir -p "$ROOT_DIR/.gradle"
  TMP=$(mktemp -d)
  ZIPURL="https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip"
  if ! curl -fL "$ZIPURL" -o "$TMP/gradle.zip"; then
    echo "Failed to download $ZIPURL" >&2
    rm -rf "$TMP"
    exit 1
  fi
  if command -v unzip >/dev/null 2>&1; then
    unzip -q "$TMP/gradle.zip" -d "$TMP"
  elif command -v python3 >/dev/null 2>&1; then
    python3 -m zipfile -e "$TMP/gradle.zip" "$TMP"
  else
    echo "unzip or python3 is required to extract the Gradle distribution" >&2
    rm -rf "$TMP"
    exit 1
  fi
  mv "$TMP/gradle-$GRADLE_VERSION" "$DIST_DIR"
  # Ensure the gradle launcher is executable
  if [[ -f "$DIST_DIR/bin/gradle" ]]; then
    chmod +x "$DIST_DIR/bin/gradle"
  fi
  rm -rf "$TMP"
  echo "Gradle $GRADLE_VERSION installed to $DIST_DIR"
fi

exec "$DIST_BIN" "$@"
