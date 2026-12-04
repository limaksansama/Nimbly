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
