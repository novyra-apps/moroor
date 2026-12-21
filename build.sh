#!/bin/bash
# Moroor 1.0.0 - build the release APK with the plain Android tools (no Gradle).
# Needs: JDK 17, Android SDK build-tools 34.0.0 and platforms/android-34.
set -e
ROOT=$(cd "$(dirname "$0")" && pwd)
SDK=${ANDROID_SDK:-$HOME/Android/Sdk}
BT=$SDK/build-tools/34.0.0
PLATFORM=$SDK/platforms/android-34/android.jar
if [ -n "$JAVA_HOME" ]; then export PATH="$JAVA_HOME/bin:$PATH"; fi
VERSION_CODE=5
VERSION_NAME=1.0.0
# the app sources (the desktop harness in the same folder is not part of the APK)
APPSRC="Canvas2D.java AndroidCanvas.java Game.java GameView.java Geo.java Level.java Levels.java MainActivity.java Painter.java Palette.java Route.java RouteUtil.java Sfx.java Store.java"
cd "$ROOT"
./prepare-res.sh
rm -rf build && mkdir -p build/classes build/dex
$BT/aapt2 compile --dir res -o build/res.zip
$BT/aapt2 link -o build/base.apk -I $PLATFORM --manifest AndroidManifest.xml \
    --min-sdk-version 24 --target-sdk-version 34 --version-code $VERSION_CODE --version-name $VERSION_NAME \
    build/res.zip --auto-add-overlay
javac -encoding UTF-8 -source 11 -target 11 -classpath $PLATFORM -d build/classes $APPSRC
$BT/d8 --release --min-api 24 --lib $PLATFORM --output build/dex $(find build/classes -name '*.class')
cd build/dex && zip -q ../base.apk classes.dex && cd "$ROOT"
$BT/zipalign -f -p 4 build/base.apk build/aligned.apk
# the release keystore is NOT in this repo: pass its path and password in the environment
$BT/apksigner sign --ks "${KEYSTORE:?set KEYSTORE to the release .jks}" \
    --ks-pass pass:"$KS_PASS" --key-pass pass:"$KS_PASS" --ks-key-alias "${KS_ALIAS:-moroor}" \
    --v1-signing-enabled true --v2-signing-enabled true \
    --out build/moroor-$VERSION_NAME.apk build/aligned.apk
$BT/apksigner verify --print-certs build/moroor-$VERSION_NAME.apk | head -8
ls -la build/moroor-$VERSION_NAME.apk
