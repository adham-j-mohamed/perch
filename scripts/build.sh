#!/usr/bin/env bash
set -euo pipefail

TOOLCHAIN_DIR="${PERCH_TOOLCHAIN:-$HOME/.local/share/perch-toolchain}"
JDK_DIR="$TOOLCHAIN_DIR/jdk"
SDK_DIR="$TOOLCHAIN_DIR/sdk"

if [[ -d "$JDK_DIR" ]]; then
  export JAVA_HOME="$JDK_DIR"
  export PATH="$JAVA_HOME/bin:$PATH"
  echo "Set JAVA_HOME=$JAVA_HOME"
fi

if [[ -d "$SDK_DIR" ]]; then
  export ANDROID_HOME="$SDK_DIR"
  export ANDROID_SDK_ROOT="$SDK_DIR"
  echo "Set ANDROID_HOME=$ANDROID_HOME"
fi

# Run the Gradle wrapper
./gradlew assembleDebug
