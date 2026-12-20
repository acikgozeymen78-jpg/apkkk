# Pofuduk Sohbet · Android (Capacitor)

Tek HTML sohbet uygulaması (`www/index.html`) bir WebView içinde çalışır. Sohbet ekranı normal kalır; **yalnızca tek gönderimli fotoğraf görüntüleyicisi açıkken** pencereye `FLAG_SECURE` konur.

## 1. Gereksinimler
- Node.js 20+ ve npm
- Android Studio (güncel sürüm; gömülü JDK 21 yeterli) + Android SDK (API 35 platformu)
- Telefon (USB hata ayıklama açık) veya emülatör

## 2. Kurulum ve debug APK
```bash
cd pofuduk-capacitor
./setup.sh                      # npm install, PeerJS kopyası, android/ üretimi, eklenti dosyaları, cap sync
cd android
./gradlew assembleDebug         # Windows: gradlew.bat assembleDebug
```
APK: `android/app/build/outputs/apk/debug/app-debug.apk`
Telefona yükle: `adb install -r app/build/outputs/apk/debug/app-debug.apk`

Android Studio ile: `npx cap open android` → Build ▸ Build APK(s) ▸ Build APK(s).
`www/index.html` değişince: `npm run sync` (kopyalar ve `cap sync` çalıştırır).

`setup.sh` şunları yapar: `android-overlay/MainActivity.java` ve `SecureScreenPlugin.java` dosyalarını `android/app/src/main/java/com/pofuduk/sohbet/` altına kopyalar (MainActivity eklentiyi `registerPlugin` ile kaydeder) ve manifestte `allowBackup`'ı kapatır.

## 3. İzinler
- **INTERNET**: Capacitor şablonuna zaten dahil. PeerJS eşleşme sunucusu (WebSocket) ve WebRTC için gerekli.
- Başka izin **ekleme**. Mikrofon/kamera yok (yalnızca WebRTC veri kanalı kullanılıyor). Fotoğraf seçimi sistem seçicisiyle olur, depolama izni gerekmez.
- `WRITE_EXTERNAL_STORAGE` yok, indirme/kaydetme kodu yok: görsel yalnızca `canvas` üzerinde çizilir.

## 4. WebView içinde PeerJS + Web Crypto
- `capacitor.config.json` içindeki `androidScheme: "https"` sayfayı `https://localhost` üzerinden sunar. Bu **güvenli bağlamdır**, bu yüzden `crypto.subtle` (PBKDF2 + AES-GCM) çalışır; şifreleme kodu değişmedi. `http` şemasına çevirirsen Web Crypto devre dışı kalır.
- PeerJS önce `www/peerjs.min.js` yerel dosyasından yüklenir, olmazsa CDN'lere düşer. Eşleşme (signaling) için yine internet gerekir (varsayılan bulut sunucusu `0.peerjs.com`, `wss://`). İki cihaz arasında doğrudan WebRTC veri kanalı kurulur; zorlu ağlarda (simetrik NAT) STUN olsa da TURN olmadan bağlantı kurulamayabilir.
- Android System WebView güncel olmalı (Chrome 90+ önerilir).
- Davet bağlantısı: WebView adresi `https://localhost` olduğu için APK içinde "Bağlantıyı kopyala" yalnızca **oda kodunu** kopyalar. Web sürümünü yayınlarsan `index.html` içindeki `WEB_BASE` sabitine adresini yaz.
- Google Fonts çevrimdışıyken yedek yazı tiplerine düşer.

## 5. FLAG_SECURE akışı
1. Alıcı "Görmek için dokun"a basar, fotoğraf çözülür.
2. `Secure.on()` → `SecureScreen.enable()` → `FLAG_SECURE` konur. Başarısız olursa APK'da fotoğraf **gösterilmez** (kart tüketilir).
3. Görüntüleyici açılır; "🛡️ Ekran görüntüsü koruması aktif" yazar.
4. Kapat'a basınca veya 10 sn dolunca: canvas sıfırlanır, DOM silinir, **ardından** `disable()` bayrağı kaldırır. Sohbet ekranında bayrak yoktur.
5. Sayfa yenilenirse ya da uygulama yok edilirse eklenti bayrağı kendisi temizler.

Test: görüntüleyici açıkken ekran görüntüsü almayı dene (sistem engeller veya siyah görüntü çıkar); Son Uygulamalar önizlemesi boş görünür. Sohbet ekranında normal ekran görüntüsü alınabilmelidir. Bazı emülatörler `FLAG_SECURE`'u uygulamaz, gerçek cihazda dene.

## 6. Sınırlar
`FLAG_SECURE` sistem ekran görüntüsünü ve ekran kaydını engeller; ekranı başka bir kamerayla çekmeyi, root'lu/özelleştirilmiş cihazları veya erişilebilirlik servislerini engelleyemez. Bu yüzden arayüzde "asla çekilemez" denmez. Belleği de tamamen sıfırlamak mümkün değil: kod tamponları sıfırlar ve tüm referansları bırakır, kalanını çöp toplayıcı temizler.
