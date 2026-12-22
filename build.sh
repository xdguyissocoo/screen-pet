#!/bin/sh
# Build Screen Pet into a signed, installable APK (no Gradle required).
set -eu

ROOT="$(cd "$(dirname "$0")" && pwd)"
AJAR="$ROOT/libs/android-33-ext5/android.jar"
BUILD="$ROOT/build"

rm -rf "$BUILD"
mkdir -p "$BUILD/gen" "$BUILD/classes" "$BUILD/dex"

aapt2 compile --dir "$ROOT/res" -o "$BUILD/res.zip"
aapt2 link \
  --manifest "$ROOT/AndroidManifest.xml" \
  -I "$AJAR" \
  --java "$BUILD/gen" \
  --min-sdk-version 24 \
  --target-sdk-version 33 \
  -o "$BUILD/base.apk" \
  "$BUILD/res.zip"

find "$ROOT/src" "$BUILD/gen" -name '*.java' > "$BUILD/sources.txt"
javac -source 8 -target 8 -encoding UTF-8 \
  -bootclasspath "$AJAR" \
  -d "$BUILD/classes" @"$BUILD/sources.txt"

find "$BUILD/classes" -name '*.class' > "$BUILD/classes.txt"
d8 --lib "$AJAR" --min-api 24 --output "$BUILD/dex" @"$BUILD/classes.txt"

(cd "$BUILD/dex" && zip -q -X "$BUILD/base.apk" classes.dex)

mkdir -p "$ROOT/keystore"
if [ ! -f "$ROOT/keystore/screenpet.jks" ]; then
  keytool -genkeypair \
    -keystore "$ROOT/keystore/screenpet.jks" -storepass screenpet123 -keypass screenpet123 \
    -alias screenpet -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Screen Pet" -noprompt >/dev/null 2>&1
fi

apksigner sign \
  --ks "$ROOT/keystore/screenpet.jks" --ks-pass pass:screenpet123 --key-pass pass:screenpet123 \
  --out "$ROOT/ScreenPet.apk" "$BUILD/base.apk"

apksigner verify --print-certs "$ROOT/ScreenPet.apk"
aapt2 dump badging "$ROOT/ScreenPet.apk" | head -10
ls -lh "$ROOT/ScreenPet.apk"
