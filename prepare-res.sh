#!/bin/bash
# The repo keeps the launcher icons at the root (they were uploaded through the GitHub web UI).
# This puts them back where aapt2 expects them.
set -e
cd "$(dirname "$0")"
for d in mdpi hdpi xhdpi xxhdpi xxxhdpi; do
  mkdir -p "res/mipmap-$d"
  cp "ic_launcher_$d.png" "res/mipmap-$d/ic_launcher.png"
done
