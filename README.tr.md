# DNS Switch

[English](README.md) | **Türkçe**

Android'in yerleşik **Private DNS (Özel DNS / DNS-over-TLS)** ayarını seçtiğin Wi-Fi ağlarında veya seçili mobil veri SIM hattında otomatik olarak kapatıp, diğer tüm ağlarda tekrar açan hafif ve sıfır bağımlılıklı Android uygulaması.

VPN yuvasını işgal etmez, harici kütüphane içermez ve **`INTERNET` izni istemez**.

---

## Neden Gerekli?

Android'in sistem Private DNS özelliği reklam engelleme ve gizlilik için çok kullanışlıdır (`dns.adguard.com`, `one.one.one.one`, `dns.google`, `dns.quad9.net` vb.), ancak şu durumlarda sorun çıkarabilir:
- **Üniversite / kurum / otel Wi-Fi ağları:** `eduroam` veya port 853'ü engelleyen / giriş ekranı (captive portal) kullanan ağlar.
- **Evde Pi-hole veya AdGuard Home kullanan ağlar:** Yerel cihaz isimlerinin çözülmesi için ev Wi-Fi'ında yerel DNS kullanılmak istenir.
- **Çift SIM cihazlar:** Kurumsal hat veya belirli bir operatörde Private DNS'in kapalı kalması gerekebilir.

DNS Switch, başka bir VPN uygulamasını engellemeden bu geçişi arka planda otomatik olarak yapar.

---

## Özellikler

- **Sistem Private DNS Kontrolü:** Doğrudan Android'in `private_dns_mode` ve `private_dns_specifier` ayarlarını yönetir (VPN simgesi çıkmaz, diğer VPN'lerle çakışmaz).
- **Wi-Fi Ağ Kuralları:** Bağlandığın Wi-Fi ağlarını otomatik hatırlar (veya elle SSID eklemeni sağlar) ve seçili ağlarda Private DNS'i geçici olarak kapatır.
- **Çift SIM Mobil Veri Kuralları:** SIM 1 ve/veya SIM 2 mobil verisinde Private DNS'i ayrı ayrı kapatabilirsin.
- **Hazır ve Özel DNS Sunucuları:** AdGuard, Cloudflare, Google ve Quad9 hızlı seçimi veya istediğin özel DoT adresi.
- **Elle Kontrol & Otomatik Geçiş:** Üstteki anahtarla elle aç/kapat veya Ayarlar'dan arka plan otomatik geçişini aç (telefon yeniden başlayınca kendiliğinden devam eder).
- **İşlem Geçmişi:** Son 30 DNS değişikliğini cihaz içinde kaydeder.
- **Gizlilik Odaklı:** Harici kütüphane yok, analiz/takip yok, **`INTERNET` izni yok**.
- **Çoklu Dil Desteği:** Cihaz dilini otomatik algılar (Türkçe, İngilizce, Almanca, İspanyolca) ve Ayarlar'dan değiştirilebilir.
- **Tema Seçenekleri:** Ayarlar'dan **Kuzey Grisi**, **Obsidyen** ve **Açık** temaları arasında anında geçiş yapabilirsin.

---

## Gereksinimler

- **Android 12 ve üzeri** (`minSdk = 31`, `targetSdk = 34`)
- Tek seferlik ADB izni için bilgisayar (veya Shizuku/ADB)

---

## Kurulum

1. APK'yı Android cihazına kur (veya Android Studio ile kaynak koddan derle).
2. Telefonunda **USB Hata Ayıklama**'yı aç, bilgisayara bağla ve şu komutu bir kez çalıştır:

   ```bash
   adb shell pm grant com.example.dnsswitch android.permission.WRITE_SECURE_SETTINGS
   ```

3. **DNS Switch → Ayarlar → İzinler** bölümünden diğer Android izinlerini ver:
   - **Konum + Arka Plan Konumu ("Her zaman izin ver"):** Android'in arka planda bağlı Wi-Fi adını (SSID) okuması için gereklidir.
   - **Telefon Durumu (isteğe bağlı):** Çift SIM cihazlarda SIM 1 ve SIM 2'yi ayrı görmek için gereklidir.
4. Ayarlar'dan **Otomatik geçiş**'i aç ve Private DNS'in kapalı kalmasını istediğin Wi-Fi ağlarını / SIM hatlarını seç.

> **Kayıtlı Wi-Fi Listesi Notu:** Android 10 ve sonrasında sistem, gizlilik nedeniyle uygulamaların telefondaki kayıtlı Wi-Fi listesini doğrudan okumasına izin vermez. DNS Switch, bağlandığın ağları **Bağlanılan Wi-Fi Ağları** altında otomatik biriktirir veya elle SSID eklemeni sağlar.

---

## İzinlerin Gerekçesi

| İzin | Amaç |
| :--- | :--- |
| `WRITE_SECURE_SETTINGS` | Android'in `private_dns_mode` ve `private_dns_specifier` ayarlarını değiştirir (ADB ile bir kez verilir). |
| `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` / `ACCESS_BACKGROUND_LOCATION` | Arka planda bağlı Wi-Fi ağının adını (SSID) okumak için Android tarafından zorunlu tutulur. |
| `READ_PHONE_STATE` | Çift SIM cihazlarda aktif mobil veri SIM yuvasını (SIM 1 / SIM 2) belirler. |
| `FOREGROUND_SERVICE` | Arka plandaki hafif ağ dinleyicisinin sistem tarafından kapatılmasını önler (Android 13+ cihazlarda bildirim izni istemez). |
| `RECEIVE_BOOT_COMPLETED` | Telefon yeniden açıldığında otomatik geçiş açıksa servisi tekrar başlatır. |

Uygulama `INTERNET` izni istemez; cihaz dışına hiçbir veri göndermez.

---

## Kaynak Koddan Derleme

1. `DnsSwitch` klasörünü **Android Studio** ile aç.
2. Gradle eşitlemesini tamamla (JDK 17, Android SDK 34).
3. **Build → Build Bundle(s) / APK(s) → Build APK(s)** ile APK üret.
