#!/usr/bin/env bash
set -euo pipefail

usage() {
  echo "Usage: $0 [--dry-run] <version>" >&2
  exit 2
}

if [ "$#" -lt 1 ]; then
  usage
fi

DRY_RUN=0
if [ "$1" = "--dry-run" ]; then
  DRY_RUN=1
  shift
fi

if [ "$#" -ne 1 ]; then
  usage
fi

VERSION=$1

git_root=$(git rev-parse --show-toplevel)
cd "$git_root"

# refuse on dirty tree unless dry-run
if [ "$DRY_RUN" -eq 0 ]; then
  if [ -n "$(git status --porcelain)" ]; then
    echo "Repository has uncommitted changes; refusing to run outside --dry-run." >&2
    exit 1
  fi
  current_branch=$(git rev-parse --abbrev-ref HEAD)
  if [ "$current_branch" != "main" ]; then
    echo "Releases must be run from main branch; current branch is $current_branch. Use --dry-run to override." >&2
    exit 1
  fi
fi

PERCH_KEYSTORE_DIR=${PERCH_KEYSTORE_DIR:-$HOME/.config/perch}
mkdir -p "$PERCH_KEYSTORE_DIR"
keystore_file="$PERCH_KEYSTORE_DIR/release.jks"
keystore_props="$PERCH_KEYSTORE_DIR/keystore.properties"

# Create keystore if missing
if [ ! -f "$keystore_file" ]; then
  echo "Keystore not found at $keystore_file; creating..."
  # password
  storepass=$(tr -dc 'A-Za-z0-9' </dev/urandom | head -c 32 || head -c 32 /dev/urandom | base64)
  keyalg=RSA
  keyalias=perch
  # find keytool
  PERCH_TOOLCHAIN=${PERCH_TOOLCHAIN:-$HOME/.local/share/perch-toolchain}
  keytool_path="${PERCH_TOOLCHAIN}/jdk/bin/keytool"
  if [ ! -x "$keytool_path" ]; then
    keytool_path=$(command -v keytool || true)
  fi
  if [ -z "$keytool_path" ]; then
    echo "keytool not found. Install JDK or set PERCH_TOOLCHAIN." >&2
    exit 1
  fi
  # create keystore
  "$keytool_path" -genkeypair -alias "$keyalias" -keyalg "$keyalg" -keysize 2048 -validity 10000 -keystore "$keystore_file" -storepass "$storepass" -keypass "$storepass" -dname "CN=Perch,O=Perch,C=US"
  # write properties
  cat > "$keystore_props" <<EOF
storePassword=$storepass
keyPassword=$storepass
keyAlias=$keyalias
EOF
  chmod 600 "$keystore_props"
  chmod 600 "$keystore_file"
  echo "Keystore and properties created in $PERCH_KEYSTORE_DIR"
fi

# Build
versionCode=$(git rev-list --count HEAD)
./gradlew assembleRelease -PversionName="$VERSION" -PversionCode="$versionCode"

# copy release APK
apk_src="app/build/outputs/apk/release/app-release.apk"
if [ ! -f "$apk_src" ]; then
  # try alternative location name
  apk_src_alt=$(find app/build/outputs/apk -type f -name "*release*.apk" | head -n 1 || true)
  if [ -n "$apk_src_alt" ]; then
    apk_src="$apk_src_alt"
  fi
fi
if [ ! -f "$apk_src" ]; then
  echo "Release APK not found after build (looked for $apk_src)." >&2
  exit 1
fi

out_apk="$git_root/perch-$VERSION.apk"
cp "$apk_src" "$out_apk"

# Find apksigner
PERCH_TOOLCHAIN=${PERCH_TOOLCHAIN:-$HOME/.local/share/perch-toolchain}
apksigner_path=""
if [ -d "$PERCH_TOOLCHAIN/build-tools" ]; then
  apksigner_path=$(find "$PERCH_TOOLCHAIN/build-tools" -type f -name apksigner | head -n 1 || true)
fi
if [ -z "$apksigner_path" ] && [ -d "$PERCH_TOOLCHAIN/sdk/build-tools" ]; then
  apksigner_path=$(find "$PERCH_TOOLCHAIN/sdk/build-tools" -type f -name apksigner | head -n 1 || true)
fi
if [ -z "$apksigner_path" ]; then
  apksigner_path=$(command -v apksigner || true)
fi
if [ -z "$apksigner_path" ]; then
  echo "apksigner not found; cannot verify APK." >&2
  exit 1
fi

# Ensure java from the toolchain is on PATH when running apksigner
if [[ "$apksigner_path" == *"$PERCH_TOOLCHAIN"* ]]; then
  export JAVA_HOME="$PERCH_TOOLCHAIN/jdk"
  export PATH="$PERCH_TOOLCHAIN/jdk/bin:$PATH"
fi

verify_out=$("$apksigner_path" verify --print-certs "$out_apk" 2>&1)
echo "$verify_out"

# extract fingerprint (prefer SHA-256 then SHA-1)
fingerprint=$(printf "%s" "$verify_out" | awk '{
  if (match($0, /SHA-256[^A-Fa-f0-9]*([A-Fa-f0-9:]{20,})/, a)) {print "SHA-256 " a[1]; exit}
  if (match($0, /SHA-1[^A-Fa-f0-9]*([A-Fa-f0-9:]{20,})/, a)) {print "SHA-1 " a[1]; exit}
}' || true)
# fallback: any long hex-like block
if [ -z "$fingerprint" ]; then
  fingerprint=$(printf "%s" "$verify_out" | grep -Eo '[A-Fa-f0-9:]{20,}' | head -n 1 || true)
fi

printf "Certificate fingerprint:\n%s\n" "$fingerprint"

if [ "$DRY_RUN" -eq 0 ]; then
  # Require explicit confirmation to create tags and GitHub releases from automation.
  # Agents and automated runs should use --dry-run. To allow a real release, set ALLOW_REAL_RELEASE=1.
  if [ "${ALLOW_REAL_RELEASE:-0}" != "1" ]; then
    echo "Refusing to create tags or GitHub releases unless ALLOW_REAL_RELEASE=1 is set. Rerun with --dry-run or set ALLOW_REAL_RELEASE=1 to proceed." >&2
    exit 1
  fi

  # create tag and GitHub release
  git tag -a "v$VERSION" -m "Perch $VERSION"
  # prepare release notes: commits since last tag in a secure temp file
  last_tag=$(git describe --tags --abbrev=0 2>/dev/null || true)
  notes_tmp=$(mktemp)
  if [ -n "$last_tag" ]; then
    git log "$last_tag"..HEAD --pretty=format:"- %s (%h)" > "$notes_tmp"
  else
    git log --pretty=format:"- %s (%h)" > "$notes_tmp"
  fi
  gh release create "v$VERSION" "$out_apk" --title "Perch $VERSION" --notes-file "$notes_tmp"
  rm -f "$notes_tmp"
fi

echo "Done."
