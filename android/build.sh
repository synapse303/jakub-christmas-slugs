#!/usr/bin/env bash
# Builds JakubSlugs.apk from ../index.html. Needs a JDK, Python 3 and the Android SDK
# (build-tools 35.0.0 and platform android-35). Raise VERSION for every new release.
#   ANDROID_HOME=~/Android/Sdk KEYSTORE=~/jakub-slugs.jks KEYSTORE_PASS=... android/build.sh
# Keep the keystore out of the repo. Updates only install over the old app if the key is the same.
set -euo pipefail
VERSION=${VERSION:-1}
cd "$(dirname "$0")"
: "${ANDROID_HOME:?}" "${KEYSTORE:?}" "${KEYSTORE_PASS:?}"
export KEYSTORE_PASS
BT=$ANDROID_HOME/build-tools/35.0.0; JAR=$ANDROID_HOME/platforms/android-35/android.jar
B=$(mktemp -d); trap 'rm -rf "$B"' EXIT
mkdir -p "$B/assets" "$B/classes" "$B/gen"
cp fonts/*.woff2 "$B/assets/"
python3 - "$B/assets/index.html" <<'PY'
import re, sys
page = open('../index.html', encoding='utf-8').read()
faces = ''.join("@font-face{font-family:'%s';font-weight:%d;src:url(%s) format('woff2')}" % f for f in [
    ('Lilita One', 400, 'lilita-one-latin-400-normal.woff2'),
    ('Nunito', 700, 'nunito-latin-700-normal.woff2'),
    ('Nunito', 900, 'nunito-latin-900-normal.woff2')])
page, n = re.subn(r'<link rel="stylesheet" href="https://fonts\.googleapis[^>]*>', '<style>' + faces + '</style>', page)
assert n == 1, 'font link not found'
open(sys.argv[1], 'w', encoding='utf-8').write(page)
PY
"$BT/aapt2" compile --dir res -o "$B/res.zip"
"$BT/aapt2" link -o "$B/a.apk" -I "$JAR" --manifest AndroidManifest.xml --java "$B/gen" -A "$B/assets" \
  --min-sdk-version 24 --target-sdk-version 35 --version-code "$VERSION" --version-name "1.$VERSION" "$B/res.zip"
javac -nowarn -source 11 -target 11 -classpath "$JAR" -d "$B/classes" $(find java "$B/gen" -name '*.java')
"$BT/d8" --release --min-api 24 --lib "$JAR" --output "$B" $(find "$B/classes" -name '*.class')
(cd "$B" && zip -q a.apk classes.dex)
"$BT/zipalign" -f -p 4 "$B/a.apk" "$B/b.apk"
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-pass env:KEYSTORE_PASS --out ../JakubSlugs.apk "$B/b.apk"
rm -f ../JakubSlugs.apk.idsig
echo "Built JakubSlugs.apk version 1.$VERSION"
