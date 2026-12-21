#!/bin/bash
set -e
ROOT=$(cd "$(dirname "$0")" && pwd)
SDK=${ANDROID_SDK:-/downloads/android}
BT=$SDK/build-tools/34.0.0
PLATFORM=$SDK/platforms/android-34/android.jar
export JAVA_HOME=${JAVA_HOME:-/downloads/build/jdk-17.0.21.1+2}
export PATH=$JAVA_HOME/bin:$PATH
VERSION_CODE=5
VERSION_NAME=1.0.0
cd "$ROOT"
rm -rf build && mkdir -p build/classes build/dex
$BT/aapt2 compile --dir res -o build/res.zip
$BT/aapt2 link -o build/base.apk -I $PLATFORM --manifest AndroidManifest.xml \
    --min-sdk-version 24 --target-sdk-version 34 --version-code $VERSION_CODE --version-name $VERSION_NAME \
    build/res.zip --auto-add-overlay
javac -encoding UTF-8 -source 11 -target 11 -classpath $PLATFORM -d build/classes $(find src -name '*.java') 2>&1 | grep -v 'bootstrap class path' || true
$BT/d8 --release --min-api 24 --lib $PLATFORM --output build/dex $(find build/classes -name '*.class')
cd build/dex && zip -q ../base.apk classes.dex && cd "$ROOT"
$BT/zipalign -f -p 4 build/base.apk build/aligned.apk
$BT/apksigner sign --ks "${KEYSTORE:-keystore/moroor.jks}" --ks-pass pass:"$KS_PASS" --key-pass pass:"$KS_PASS" \
    --ks-key-alias moroor --v1-signing-enabled true --v2-signing-enabled true \
    --out build/moroor-$VERSION_NAME.apk build/aligned.apk
$BT/apksigner verify --print-certs build/moroor-$VERSION_NAME.apk | head -8
ls -la build/moroor-$VERSION_NAME.apk
