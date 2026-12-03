#!/bin/bash
set -e
MODE="$1"
if [ "$MODE" = "debug" ]; then D=true; else D=false; fi
export JAVA_HOME='C:\\Program Files\\Java\\jdk-25.0.3'
JAR="/c/Program Files/Java/jdk-25.0.3/bin/jar.exe"
BT=/d/Android/sdk/build-tools/37.0.0
AJ=/d/Android/sdk/platforms/android-36/android.jar
cd /d/核心记忆/ebottle
cat > src/e/bottle/BuildCfg.java <<EOF
package e.bottle;

public final class BuildCfg {
    public static final boolean DEBUG = $D;
    private BuildCfg() {}
}
EOF
rm -rf gen classes res.zip base.apk unsigned.apk classes.dex dexout bin
mkdir -p gen classes dexout bin
"$BT/aapt2.exe" compile --dir res -o res.zip
"$BT/aapt2.exe" link -o base.apk -I "$AJ" --manifest AndroidManifest.xml res.zip --java gen --min-sdk-version 24 --target-sdk-version 36
find src gen -name '*.java' > srcs.txt
javac -encoding UTF-8 --release 17 -nowarn -cp "$AJ" -d classes @srcs.txt
find classes -name '*.class' > cls.txt
"$BT/d8.bat" --lib "$AJ" --min-api 24 --output . @cls.txt 2>&1 | grep -viE 'warning|native-access' || true
cp classes.dex dexout/
(cd dexout && "$JAR" uf ../base.apk classes.dex)
"$BT/zipalign.exe" -f 4 base.apk unsigned.apk
KS=/d/Android/debug.keystore
[ -f "$KS" ] || "/c/Program Files/Java/jdk-25.0.3/bin/keytool.exe" -genkeypair -keystore "$KS" -alias androiddebugkey -storepass android -keypass android -dname "CN=Android Debug,O=Android,C=US" -keyalg RSA -keysize 2048 -validity 10000
"$BT/apksigner.bat" sign --ks "$KS" --ks-pass pass:android --key-pass pass:android --out bin/ebottle.apk unsigned.apk
"$BT/apksigner.bat" verify bin/ebottle.apk
echo "BUILD_OK ($MODE)"
ls -l bin/ebottle.apk
