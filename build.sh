#!/bin/bash
# Moroor 1.0.0 - build the release APK with the plain Android tools (no Gradle).
#
# Needs: JDK 17 (JAVA_HOME, or javac on PATH) and an Android SDK with a build-tools
# (aapt2, d8, zipalign, apksigner) and a platform android.jar.
#
# Everything is read from the environment, nothing is machine-specific:
#   ANDROID_HOME         SDK root (falls back to ANDROID_SDK_ROOT, then ~/Android/Sdk)
#   ANDROID_JAR          explicit android.jar (default: $ANDROID_HOME/platforms/*/android.jar, newest)
#   ANDROID_BUILD_TOOLS  explicit build-tools dir (default: $ANDROID_HOME/build-tools/*/, newest)
#   KEYSTORE             release keystore. Without it the APK is still built, just unsigned.
#   KS_PASS              keystore and key password
#   KS_ALIAS             key alias (default: moroor)
set -e
ROOT=$(cd "$(dirname "$0")" && pwd)

if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/javac" ]; then
  export PATH="$JAVA_HOME/bin:$PATH"
elif ! command -v javac >/dev/null 2>&1; then
  echo "error: no JDK found. Set JAVA_HOME to a JDK 17, or put javac on PATH." >&2; exit 1
fi

SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-${ANDROID_SDK:-$HOME/Android/Sdk}}}"
AJ="${ANDROID_JAR:-}"
[ -n "$AJ" ] || AJ=$(ls -1 "$SDK"/platforms/*/android.jar 2>/dev/null | sort -V | tail -1)
if [ -z "$AJ" ] || [ ! -f "$AJ" ]; then
  echo "error: android.jar not found. Set ANDROID_HOME to your SDK root (looked in $SDK/platforms/*/android.jar) or set ANDROID_JAR." >&2; exit 1
fi
BT="${ANDROID_BUILD_TOOLS:-}"
[ -n "$BT" ] || BT=$(ls -1d "$SDK"/build-tools/*/ 2>/dev/null | sort -V | tail -1)
BT="${BT%/}"
if [ -z "$BT" ] || [ ! -x "$BT/aapt2" ]; then
  echo "error: build-tools not found. Set ANDROID_BUILD_TOOLS, or install build-tools under $SDK/build-tools." >&2; exit 1
fi
echo "android.jar: $AJ"
echo "build-tools: $BT"

# the version lives in AndroidManifest.xml only, so the APK, the file name and the
# manifest can never disagree
VERSION_NAME=$(sed -n 's/.*android:versionName="\([^"]*\)".*/\1/p' AndroidManifest.xml | head -1)
VERSION_CODE=$(sed -n 's/.*android:versionCode="\([^"]*\)".*/\1/p' AndroidManifest.xml | head -1)
if [ -z "$VERSION_NAME" ] || [ -z "$VERSION_CODE" ]; then
  echo "error: AndroidManifest.xml has no android:versionName / android:versionCode" >&2; exit 1
fi

# the app sources (the desktop harness in the same folder is not part of the APK)
APPSRC="Canvas2D.java AndroidCanvas.java Game.java GameView.java Geo.java Level.java Levels.java MainActivity.java Painter.java Palette.java Route.java RouteUtil.java Sfx.java Store.java"
cd "$ROOT"
bash ./prepare-res.sh
rm -rf build && mkdir -p build/classes build/dex
"$BT/aapt2" compile --dir res -o build/res.zip
"$BT/aapt2" link -o build/base.apk -I "$AJ" --manifest AndroidManifest.xml \
    --min-sdk-version 24 --target-sdk-version 34 build/res.zip --auto-add-overlay
javac -encoding UTF-8 -source 11 -target 11 -classpath "$AJ" -d build/classes $APPSRC
"$BT/d8" --release --min-api 24 --lib "$AJ" --output build/dex $(find build/classes -name '*.class')
(cd build/dex && zip -q ../base.apk classes.dex)
"$BT/zipalign" -f -p 4 build/base.apk build/aligned.apk

OUT="build/moroor-$VERSION_NAME.apk"
if [ -n "$KEYSTORE" ]; then
  "$BT/apksigner" sign --ks "$KEYSTORE" --ks-pass pass:"$KS_PASS" --key-pass pass:"$KS_PASS" \
      --ks-key-alias "${KS_ALIAS:-moroor}" --v1-signing-enabled true --v2-signing-enabled true \
      --out "$OUT" build/aligned.apk
  "$BT/apksigner" verify --print-certs "$OUT" | head -8
else
  cp build/aligned.apk "$OUT"
  echo "warning: no KEYSTORE set - built $OUT UNSIGNED. Set KEYSTORE (and KS_PASS) to sign it."
fi
echo "manifest: versionName=$VERSION_NAME versionCode=$VERSION_CODE"
"$BT/aapt2" dump badging "$OUT" | head -1
ls -la "$OUT"
