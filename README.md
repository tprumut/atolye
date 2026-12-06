# Atölye — Modüler Android Araç Uygulaması

Atölye, tüm araçların **tek bir APK** içinde eklenti (plugin) olarak derlendiği bir Android uygulamasıdır. Eklentiler ayrı uygulama değildir; Atölye'nin içinde modül olarak yaşar ve kendi arayüzünü/servislerini kendi paketinde tutar.

## Proje Yapısı

```
Atolye/
├── app/                        # Ana uygulama (Atölye) — tek APK
├── core/
│   ├── design/                 # Tasarım sistemi (renk, tipografi, şekil, ikon, scaffold)
│   ├── contract/               # Paylaşılan veri sözleşmeleri (PluginMetadata, InstalledPlugin)
│   └── plugin-base/            # Eklenti altyapısı (PluginProvider, Activity/servis tabanları)
├── plugins/
│   ├── speedmeter/             # Hız Göstergesi
│   ├── keepawake/              # Ekranı Açık Tut
│   ├── uykucu/                 # Uyku Zamanlayıcı
│   ├── ses-secici/             # Ses Çıkış Seçici
│   ├── izin-yoneticisi/        # İzin Yöneticisi (salt okunur)
│   └── auto-scroll/            # Otomatik Kaydırma
├── store/
│   └── catalog.json            # Mağaza kataloğu (GitHub'dan çalışma anında indirilir)
├── keystore/                   # Kalıcı imza anahtarı
├── docs/                       # Tarihsel tasarım notları
├── gradle/                     # Gradle wrapper dosyaları
├── .github/workflows/          # Otomatik APK release
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew / gradlew.bat
└── README.md
```

### Katmanların görevleri

| Katman | Görev |
|--------|-------|
| `app` | Uygulama girişi, ekran yönlendirme, mağaza, ana ekran |
| `core:design` | Ortak Compose tasarım sistemi ve 4 tema |
| `core:contract` | Modüller arası veri modelleri |
| `core:plugin-base` | Eklentilerin ortak taban sınıfları ve yardımcıları |
| `plugins:*` | Her eklentinin kendi UI, servis ve manifesti |
| `store/catalog.json` | Uygulamanın çalışma anında okuduğu mağaza kataloğu |

> `store/` bir kod modülü değildir. Uygulama kataloğu
> `https://raw.githubusercontent.com/tprumut/atolye/master/store/catalog.json`
> adresinden indirir; bu yüzden klasör kök dizinde ve `store` adıyla kalmalıdır.

## Temalar

Yalnızca 4 tema desteklenir; varsayılan **EDITORIAL**'dır:

1. `EDITORIAL` — Editoryal İsviçre
2. `CYBER` — Neon Siber
3. `RETRO_BRASS` — Retro Pirinç
4. `BRUTALIST` — Brutalist Turuncu

Her tema yalnızca renkleri değil; kart yapısını, yerleşimi, ikonları, başlığı ve alt menüyü de değiştirir.

## Eklentiler

### 1. Hız Göstergesi (`plugins/speedmeter`)
- Foreground service ve dinamik bildirim
- `TrafficStats` tabanlı ölçüm
- Ağ modu: Toplam / Sadece Wi-Fi / Sadece Mobil
- Birim her yerde **MB/s**, tek ondalık, `Locale.getDefault()`

### 2. Ekranı Açık Tut (`plugins/keepawake`)
- Overlay pencere + `FLAG_KEEP_SCREEN_ON`
- Quick Settings Tile
- Manuel, Zamanlı, Süresiz ve Uygulama bazlı modlar

### 3. Uykucu (`plugins/uykucu`)
- Geri sayım zamanlayıcı; bitişte ekran kilitleme
- Erişilebilirlik servisi ve kesin alarm desteği
- Bildirim üzerinden uzatma/durdurma

### 4. Ses Seçici (`plugins/ses-secici`)
- Bluetooth / kablolu / USB / hoparlör çıkış seçimi
- Cihaz bazında ses ve yönlendirme tercihleri

### 5. İzin Yöneticisi (`plugins/izin-yoneticisi`)
- **Salt okunur** izin ve paket listesi
- Kurulu uygulamaların izin durumunu tek ekranda gösterir

### 6. Otomatik Kaydırma (`plugins/auto-scroll`)
- X'te Zamanlı 15 sn, Reddit/Instagram'da Sürekli mod
- Video/reels oynatmaz; yalnızca dokunmatik kaydırma hareketi gönderir
- Bölünmüş ekranda **Aktif / Sol-Üst / Sağ-Alt** hedef seçimi
- Kaydırma açıkken sürüklenebilir yüzen durdurma tuşu

## Gereksinimler

- JDK 17+
- Android SDK API 34
- Gradle wrapper (projede mevcut)

## Derleme ve Kurulum

```bash
# Debug APK (tüm eklentiler dahil)
./gradlew :app:assembleDebug

# Release APK
./gradlew :app:assembleRelease
```

APK konumu:

```
app/build/outputs/apk/debug/app-debug.apk
```

Cihaza USB ADB ile kurulum:

```bash
./gradlew :app:installDebug
# veya
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

> Geliştirme, test ve kurulum **USB ADB** ile yapılır; kablosuz ADB kullanılmaz.

## Otomatik Release

`master` dalına yapılan her push'ta `.github/workflows/release.yml` çalışır:

1. `app/build.gradle.kts` içindeki `versionName` okunur.
2. Debug APK derlenir.
3. `v<versionName>` etiketiyle GitHub Release oluşturulur/güncellenir.

APK elle dağıtılmaz; sürüm numarası artırılıp push edilmesi yeterlidir.

## Yeni Eklenti Ekleme

1. `plugins/<ad>/` altında yeni bir `com.android.library` modülü oluştur.
2. `settings.gradle.kts` içine `include(":plugins:<ad>")` ekle.
3. `app/build.gradle.kts` bağımlılıklarına `implementation(project(":plugins:<ad>"))` ekle.
4. Modülde `PluginProvider` arayüzünü uygulayan bir `object` tanımla.
5. Activity'yi `BasePluginActivity`'den türet ve `pluginMetadata` bilgisini provider'dan al.
6. Manifest'e Activity/servis/receiver kayıtlarını ekle.
7. Provider'ı `com.atolye.host.plugins.BuiltInPlugins.all` listesine ekle.
8. `core:design` bileşenlerini kullanarak arayüzü yaz.
9. Derle ve USB ADB ile test et.
