# Nabiz / Nabız

**SEM Technology** · Paket adı: `com.semtechnology.nabiz`

Tek parmakla oynanan, müziği oyuncunun hareketleriyle şekillenen hipnotik bir halka oyunu. Oyun İngilizce açılır; telefon dili Türkçe ise Türkçe gelir.

- Yukarı kaydır: bir halka dışarı · Aşağı kaydır: bir halka içeri
- Işıkları topla, kırmızı engellerden kaç. 2 halkayla başlar, 20. topta 3. halka açılır.
- Güçler, altın yağmuru, elmas, zincir, kusursuz tur bonusları ve günlük görevler.

## Bağlantılar
- **Gizlilik politikası:** https://serimgencaslan.github.io/nabiz-app/privacy.html (GitHub Pages açıldıktan sonra) — hemen kullanılabilir yedek: https://github.com/serimgencaslan/nabiz-app/blob/main/PRIVACY.md
- **Tarayıcıda oyna:** https://serimgencaslan.github.io/nabiz-app/

GitHub Pages'i açmak için: Settings → Pages → Source: *Deploy from a branch* → Branch: `main`, klasör: `/docs` → Save.

## Yapı
- Oyun tek dosya: `app/src/main/assets/index.html` (web sürümü `docs/index.html` aynı dosyanın kopyası).
- Android kabuğu: tam ekran WebView (`MainActivity.java`), hedef Android 16 (API 36).
- Reklam: Google AdMob geçiş (interstitial) reklamı, **her 5 oyun sonunda bir** (iki reklam arası en az 90 sn). Sayaç uygulama kapansa da korunur. AB/İngiltere için Google UMP onay penceresi ve menüde "Privacy settings" düğmesi var.

## AdMob kimlikleri
`gradle.properties` içindeki `ADMOB_APP_ID` ve `ADMOB_INTERSTITIAL_ID` şu an Google'ın **test** kimlikleri. AdMob'da uygulama + Interstitial reklam birimi oluşturunca gerçek kimlikleri buraya yaz. Test APK'sı (debug) her zaman test reklamı gösterir; gerçek reklamlar sadece Play'e giden AAB'de çıkar. Kendi reklamlarına tıklama — AdMob hesabı kapatılabilir.

## Derleme
`main`'e her gönderimde GitHub Actions:
- Test APK → Releases → "Nabiz test APK"
- Play için AAB → Actions çalışmasında `nabiz-play-aab` (versionCode her derlemede artar)

AAB'nin Play'e yüklenebilmesi için yükleme anahtarıyla imzalanması gerekir. Depoya şu Secrets eklenince otomatik imzalanır (Settings → Secrets and variables → Actions):
`NABIZ_KEYSTORE_BASE64`, `NABIZ_KEYSTORE_PASSWORD`, `NABIZ_KEY_ALIAS`, `NABIZ_KEY_PASSWORD`.
