#!/usr/bin/env bash
# Kullanım: ./setup.sh   (Node 20+ gerekir)
set -e
npm install
mkdir -p www
cp node_modules/peerjs/dist/peerjs.min.js www/      # PeerJS uygulamayla birlikte gelir (CDN yedek kalır)
[ -d android ] || npx cap add android
PKG=android/app/src/main/java/com/pofuduk/sohbet
mkdir -p "$PKG"
cp android-overlay/*.java "$PKG/"                    # MainActivity + SecureScreenPlugin
perl -pi -e 's/android:allowBackup="true"/android:allowBackup="false"/' android/app/src/main/AndroidManifest.xml
npx cap sync android
echo "Tamam. Sonraki adım: cd android && ./gradlew assembleDebug"
