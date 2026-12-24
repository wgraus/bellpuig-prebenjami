#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
export JAVA_HOME="${JAVA_HOME:-$HOME/workspace/android-meteo/toolchain/jdk}"
export PATH="$JAVA_HOME/bin:$PATH"
SDK="${ANDROID_SDK:-$HOME/workspace/android-meteo/toolchain/sdk}"
BT="$SDK/build-tools/34.0.0"; ANDROID_JAR="$SDK/platforms/android-34/android.jar"
if [ ! -f res/drawable/ic_launcher.png ] || [ ! -f res/drawable/logo.png ]; then python3 make_icons.py; fi
OUT="$PWD/build"; mkdir -p "$OUT/classes" "$OUT/dex" "$OUT/res" "$OUT/gen"
"$BT/aapt2" compile --dir res -o "$OUT/res/res.zip"
"$BT/aapt2" link -o "$OUT/app-unsigned.apk" -I "$ANDROID_JAR" --manifest AndroidManifest.xml "$OUT/res/res.zip" --java "$OUT/gen" --min-sdk-version 26 --target-sdk-version 34 --version-code 2 --version-name 1.1
find src "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
javac --release 11 -encoding UTF-8 -cp "$ANDROID_JAR" -d "$OUT/classes" @ "$OUT/sources.txt" 2>/dev/null || javac --release 11 -encoding UTF-8 -cp "$ANDROID_JAR" -d "$OUT/classes" @"$OUT/sources.txt"
"$BT/d8" --min-api 26 --lib "$ANDROID_JAR" --output "$OUT/dex" $(find "$OUT/classes" -name '*.class')
cp "$OUT/app-unsigned.apk" "$OUT/app-with-dex.apk"; (cd "$OUT/dex" && zip -q "$OUT/app-with-dex.apk" classes.dex)
"$BT/zipalign" -f -p 4 "$OUT/app-with-dex.apk" "$OUT/app-aligned.apk"
: "${KEYSTORE_PASSWORD:?Defineix KEYSTORE_PASSWORD}"
if [ ! -f keystore.jks ]; then keytool -genkeypair -keystore keystore.jks -alias bellpuigprebenjami -keyalg RSA -keysize 2048 -validity 10000 -storepass "$KEYSTORE_PASSWORD" -keypass "$KEYSTORE_PASSWORD" -dname "CN=Bellpuig Prebenjami, O=Wenceslau, C=ES"; fi
"$BT/apksigner" sign --ks keystore.jks --ks-pass "pass:$KEYSTORE_PASSWORD" --key-pass "pass:$KEYSTORE_PASSWORD" --ks-key-alias bellpuigprebenjami --out "$OUT/bellpuig-prebenjami.apk" "$OUT/app-aligned.apk"
"$BT/apksigner" verify --verbose "$OUT/bellpuig-prebenjami.apk"
"$BT/aapt2" dump badging "$OUT/bellpuig-prebenjami.apk" | head -5
ls -la "$OUT/bellpuig-prebenjami.apk"
