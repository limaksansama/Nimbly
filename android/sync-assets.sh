#!/usr/bin/env bash
# Copies the web app into the Android project so Gradle can package it.
# The site files stay the single source of truth at the repository root;
# android/app/src/main/assets is generated and git-ignored.
set -euo pipefail

root="$(cd "$(dirname "$0")/.." && pwd)"
dest="$root/android/app/src/main/assets"

if [ ! -f "$root/index.html" ]; then
  echo "sync-assets.sh: no index.html at $root" >&2
  exit 1
fi

rm -rf "$dest"
mkdir -p "$dest"

# sw.js is left out on purpose: the assets are local, and a cached service
# worker would keep serving the previous APK's code after an update.
cp "$root/index.html" "$root/app.css" "$root/manifest.webmanifest" "$dest/"
cp -R "$root/js" "$root/assets" "$root/dice-box" "$dest/"

echo "web assets -> $dest ($(du -sh "$dest" | cut -f1))"

# One signing key, generated once and reused: a fresh key per build would make
# the next APK refuse to install over the previous one, and a reinstall wipes
# the heroes kept in localStorage. The workflow caches this directory.
keystore="$root/android/.keystore/nimbly.jks"
if [ ! -f "$keystore" ]; then
  if command -v keytool >/dev/null 2>&1; then
    mkdir -p "$(dirname "$keystore")"
    keytool -genkeypair -keystore "$keystore" \
      -alias "${NIMBLY_KEY_ALIAS:-nimbly}" \
      -storepass "${NIMBLY_STORE_PASSWORD:-nimbly}" \
      -keypass "${NIMBLY_KEY_PASSWORD:-nimbly}" \
      -keyalg RSA -keysize 2048 -validity 10950 \
      -dname "CN=Nimbly, O=Nimbly, C=FR"
    echo "signing key -> $keystore"
  else
    echo "sync-assets.sh: no keytool found, APK signing will need android/.keystore" >&2
  fi
fi
