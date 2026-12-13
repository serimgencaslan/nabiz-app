# Nabız

Tek parmakla oynanan, müziği oyuncunun hareketleriyle şekillenen hipnotik bir halka oyunu.

- Yukarı kaydır: bir halka dışarı · Aşağı kaydır: bir halka içeri
- Işıkları topla, kırmızı engellerden kaç. Oyun 2 halkayla başlar, 20. topta 3. halka açılır.
- Güçler: kalkan, yavaş zaman, mıknatıs, x2 puan; altın yağmuru, elmas, zincir, kusursuz tur bonusları; günlük görevler.

## Yapı
- Oyunun tamamı tek dosya: `app/src/main/assets/index.html` (HTML + JS, Web Audio ile üretilen müzik).
- Android kabuğu: tam ekran WebView (`app/src/main/java/com/serim/nabiz/MainActivity.java`).

## APK
`main` dalına her gönderimde GitHub Actions test APK'sını derler:
- **Releases → "Nabız test APK"** sayfasında `nabiz-test.apk`
- ya da Actions'taki çalışmada `nabiz-apk` dosyası.

Yerelde: Android Studio ile aç → Build → Build APK(s), veya `./gradlew assembleDebug`.
