#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SDK_ROOT="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/Android/Sdk}}"
BUILD_TOOLS="$(find "$SDK_ROOT/build-tools" -mindepth 1 -maxdepth 1 -type d | sort -V | tail -1)"
ANDROID_JAR="$(find "$SDK_ROOT/platforms" -name android.jar | sort -V | tail -1)"
OUT="$ROOT/dist"
WORK="$ROOT/build/manual"

mkdir -p "$OUT" "$WORK/classes" "$WORK/dex"
"$BUILD_TOOLS/aapt2" compile --dir "$ROOT/app/src/main/res" -o "$WORK/res.zip"
"$BUILD_TOOLS/aapt2" link -o "$WORK/unsigned.apk" -I "$ANDROID_JAR" \
  --manifest "$ROOT/app/src/main/AndroidManifest.xml" "$WORK/res.zip"
find "$ROOT/app/src/main/java" -name '*.java' > "$WORK/sources.txt"
javac -source 8 -target 8 -bootclasspath "$ANDROID_JAR" -d "$WORK/classes" @"$WORK/sources.txt"
"$BUILD_TOOLS/d8" --lib "$ANDROID_JAR" --min-api 14 --output "$WORK/dex" $(find "$WORK/classes" -name '*.class')
cp "$WORK/unsigned.apk" "$WORK/with-dex.apk"
(cd "$WORK/dex" && zip -q "$WORK/with-dex.apk" classes.dex)
"$BUILD_TOOLS/zipalign" -f 4 "$WORK/with-dex.apk" "$WORK/aligned.apk"

KEYSTORE="$WORK/debug.keystore"
if [ ! -f "$KEYSTORE" ]; then
  keytool -genkeypair -keystore "$KEYSTORE" -storepass android -keypass android \
    -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Android Debug,O=LiteCar,C=CN" >/dev/null
fi
"$BUILD_TOOLS/apksigner" sign --ks "$KEYSTORE" --ks-pass pass:android \
  --key-pass pass:android --out "$OUT/LiteCar-debug.apk" "$WORK/aligned.apk"
"$BUILD_TOOLS/apksigner" verify --verbose "$OUT/LiteCar-debug.apk"
echo "Built: $OUT/LiteCar-debug.apk"
