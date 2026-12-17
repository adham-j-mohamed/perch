#!/usr/bin/env bash
set -euo pipefail

TOOLCHAIN_DIR="${PERCH_TOOLCHAIN:-$HOME/.local/share/perch-toolchain}"
JDK_DIR="$TOOLCHAIN_DIR/jdk"
SDK_DIR="$TOOLCHAIN_DIR/sdk"
TMP_DIR=""

mkdir -p "$TOOLCHAIN_DIR"

cleanup() {
  if [[ -n "$TMP_DIR" && -d "$TMP_DIR" ]]; then
    rm -rf "$TMP_DIR"
  fi
}
trap cleanup EXIT

echo "Using toolchain dir: $TOOLCHAIN_DIR"

if [[ -d "$JDK_DIR" && -d "$SDK_DIR" ]]; then
  echo "Toolchain already installed in $TOOLCHAIN_DIR"
  exit 0
fi

# 1) Install Temurin JDK 17 to $JDK_DIR (skip if present)
if [[ -d "$JDK_DIR" ]]; then
  echo "JDK already present, skipping"
else
  echo "Downloading Temurin JDK 17..."
  TMP_DIR=$(mktemp -d)
  JDK_URL="https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.8+7/OpenJDK17U-jdk_x64_linux_hotspot_17.0.8_7.tar.gz"
  echo "Fetching $JDK_URL"
  if ! curl -fL "$JDK_URL" -o "$TMP_DIR/jdk.tar.gz"; then
    echo "Failed to download $JDK_URL" >&2
    exit 1
  fi
  mkdir -p "$JDK_DIR"
  tar -xzf "$TMP_DIR/jdk.tar.gz" -C "$TMP_DIR"
  # move extracted folder contents into JDK_DIR
  EXTRACTED_JDK_DIR=$(find "$TMP_DIR" -maxdepth 1 -type d -name "jdk-*" -print -quit || true)
  if [[ -z "$EXTRACTED_JDK_DIR" ]]; then
    # Some packages have different names, pick first dir
    EXTRACTED_JDK_DIR=$(find "$TMP_DIR" -mindepth 1 -maxdepth 1 -type d | head -n1 || true)
  fi
  if [[ -z "$EXTRACTED_JDK_DIR" ]]; then
    echo "JDK archive extracted but no folder found" >&2
    exit 1
  fi
  mv "$EXTRACTED_JDK_DIR"/* "$JDK_DIR"/
  echo "JDK installed to $JDK_DIR"
  rm -rf "$TMP_DIR" && TMP_DIR=""
fi

# 2) Install Android command-line tools to $SDK_DIR (skip if present)
if [[ -d "$SDK_DIR" ]]; then
  echo "Android SDK already present, skipping"
else
  echo "Downloading Android command-line tools..."
  TMP_DIR=$(mktemp -d)
  CMDLINE_URL="https://dl.google.com/android/repository/commandlinetools-linux-9477386_latest.zip"
  echo "Fetching $CMDLINE_URL"
  if ! curl -fL "$CMDLINE_URL" -o "$TMP_DIR/tools.zip"; then
    echo "Failed to download $CMDLINE_URL" >&2
    exit 1
  fi
  mkdir -p "$SDK_DIR/cmdline-tools"
  # Extract the zip. Prefer unzip, fall back to python3 -m zipfile
  if command -v unzip >/dev/null 2>&1; then
    unzip -q "$TMP_DIR/tools.zip" -d "$TMP_DIR"
  elif command -v python3 >/dev/null 2>&1; then
    python3 -m zipfile -e "$TMP_DIR/tools.zip" "$TMP_DIR"
  else
    echo "unzip or python3 is required to extract the Android command-line tools" >&2
    rm -rf "$TMP_DIR"
    exit 1
  fi
  # The zip usually contains a folder named cmdline-tools
  if [[ -d "$TMP_DIR/cmdline-tools" ]]; then
    mv "$TMP_DIR/cmdline-tools" "$SDK_DIR/cmdline-tools/latest"
  else
    # Some zips contain 'tools' or other top-level dir
    FIRST_DIR=$(find "$TMP_DIR" -mindepth 1 -maxdepth 1 -type d | head -n1)
    if [[ -n "$FIRST_DIR" ]]; then
      mv "$FIRST_DIR" "$SDK_DIR/cmdline-tools/latest"
    else
      echo "Unexpected contents in Android command-line tools archive" >&2
      rm -rf "$TMP_DIR"
      exit 1
    fi
  fi
  # Ensure sdkmanager and other tools are executable
  if [[ -d "$SDK_DIR/cmdline-tools/latest/bin" ]]; then
    chmod +x "$SDK_DIR/cmdline-tools/latest/bin"/* || true
  fi
  echo "Android command-line tools installed to $SDK_DIR"
  rm -rf "$TMP_DIR" && TMP_DIR=""
fi

# 3) Use sdkmanager to install platform-tools, platforms;android-35, build-tools;35.0.0
export JAVA_HOME="$JDK_DIR"
export PATH="$JAVA_HOME/bin:$PATH"
export ANDROID_SDK_ROOT="$SDK_DIR"

# Accept licenses and install packages
CMDLINE_TOOLS_BIN="$SDK_DIR/cmdline-tools/latest/bin/sdkmanager"
if [[ ! -x "$CMDLINE_TOOLS_BIN" ]]; then
  echo "sdkmanager not found at $CMDLINE_TOOLS_BIN" >&2
  exit 1
fi

# sdkmanager needs the ANDROID_SDK_ROOT environment variable; use yes to accept licenses
echo "Installing Android SDK packages (platform-tools, platforms;android-35, build-tools;35.0.0)"
if ! yes | "$CMDLINE_TOOLS_BIN" --sdk_root="$SDK_DIR" "platform-tools" "platforms;android-35" "build-tools;35.0.0" >/dev/null; then
  echo "sdkmanager failed" >&2
  exit 1
fi

# 4) Write local.properties at repo root pointing to sdk.dir if run from a project
if [[ -f "./settings.gradle.kts" || -f "./settings.gradle" ]]; then
  echo "sdk.dir=$SDK_DIR" > local.properties
  echo "Wrote local.properties with sdk.dir=$SDK_DIR"
fi

echo "Toolchain setup complete"
exit 0
