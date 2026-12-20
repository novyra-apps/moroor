#!/bin/bash
set -e
ROOT=$(cd "$(dirname "$0")" && pwd)
SDK=${ANDROID_SDK:-$HOME/Android/Sdk}
BT=$SDK/build-tools/34.0.0
PLATFORM=$SDK/platforms/android-34/android.jar
cd $ROOT
./prepare-res.sh
rm -rf build && mkdir -p build/classes build/dex
$BT/aapt2 compile --dir res -o build/res.zip
$BT/aapt2 link -o build/base.apk -I $PLATFORM --manifest AndroidManifest.xml \
    --min-sdk-version 24 --target-sdk-version 34 --version-code 3 --version-name 0.2.1 \
    build/res.zip --auto-add-overlay
javac -encoding UTF-8 -source 11 -target 11 -classpath $PLATFORM -d build/classes *.java 2>&1 | grep -v 'bootstrap class path' || true
$BT/d8 --release --min-api 24 --lib $PLATFORM --output build/dex $(find build/classes -name '*.class')
cd build/dex && zip -q ../base.apk classes.dex && cd $ROOT
$BT/zipalign -f -p 4 build/base.apk build/aligned.apk
$BT/apksigner sign --ks "${KEYSTORE:-keystore/moroor.jks}" --ks-pass pass:"$KS_PASS" --key-pass pass:"$KS_PASS" \
    --ks-key-alias moroor --v1-signing-enabled true --v2-signing-enabled true \
    --out build/moroor-0.2.1.apk build/aligned.apk
$BT/apksigner verify --print-certs build/moroor-0.2.1.apk | head -8
ls -la build/moroor-0.2.1.apk
