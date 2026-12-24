# Nöbet

Android TV kutusunda RTSP kamera duvarı. Her şey aynı ağdaki telefon veya bilgisayarın
tarayıcısından yönetilir; kumandaya gerek yoktur.

| TV | Yönetim sayfası |
|---|---|
| ![TV](docs/tv.png) | ![Web](docs/web.png) |

## Kurulum (Windows)

Hazır APK deponun kökünde durur (`nobet-*.apk`). Depoyu "Code → Download ZIP" ile indirin (veya teslim zip'ini kullanın), bir klasöre açıp o klasörde PowerShell'de:

```powershell
powershell -ExecutionPolicy Bypass -File .\kur.ps1
```

Betik `adb` yoksa sorarak indirir, uygulamayı kurar, "üzerinde göster" iznini verir ve başlatır.
Kutunun adresi farklıysa `-Kutu 192.168.1.50:5555` ekleyin. Güncelleme için aynı komut.

Elle kurmak isterseniz:

```powershell
adb install -r nobet-1.9.0.apk
adb shell appops set tr.nobet.tv SYSTEM_ALERT_WINDOW allow
adb shell am start -n tr.nobet.tv/.tv.WallActivity
```

## İlk kullanım

1. Tarayıcıda `http://KUTU_IP:8080` adresini açın (adres ve QR kod TV ekranında da yazar).
   Giriş, şifre veya kod yoktur.
2. **Kameralar → Kamera ekle.** Ana akış adresini yazın; varsa alt akışı, kullanıcı adını ve
   şifreyi ekleyin. Tam adres yapıştırırsanız (`rtsp://kullanici:sifre@ip:554/yol`) parçalarına ayrılır.
3. **Ana akışı test et** ile deneyin, sonra **Kaydet**.

Kameralarınızın adres biçimi marka ve modele göre değişir; üreticinin belgesine bakın.

## Yönetim sayfası

- **TV:** açılır listeden kamera seçin (veya ‹ › okları); TV o kamerayı tam ekran gösterir. Sayfada
  aynı kameranın **canlı görüntüsü** oynar. Sağda düzen, sırayla gezme ve kamera adları.
- **Zoom:** tek kamerada fare tekerleği veya iki parmakla büyütülür, sürükleyince kayar. Büyütme
  dijitaldir ve 0,5 adımlarla ilerler; en fazla değer Ayarlar'dan seçilir.
- **Küçük kutucuklar:** Allwinner kutular çok küçültülen görüntüyü donanım katmanında gösteremez.
  Izgarada seçtiğiniz akış aynen oynatılır; büyük gelirse GPU çizer ve web arayüzü uyarır.
  Ölçmek için: `powershell -ExecutionPolicy Bypass -File .\kompozisyon.ps1`
- **Izgarayı birleştir (deneme):** Ayarlar'dan açılır. 4'lü ızgarada dört görüntü GPU ile tek yüzeyde
  çizilir. Sorun olursa kapatın; eski yönteme döner.
- **Kameralar:** ekle, düzenle, sil (geri alınabilir), kopyala, kapat, sürükleyerek veya
  ok düğmeleriyle sırala.
- **Durum:** çözünürlük, kodek, fps, yeniden bağlanma, düşen kare, bellek, sıcaklık, anlık ve toplam ağ
  trafiği, Wi-Fi sinyali, işlemci kullanımı, günlükler. Android'in uygulamaya kapattığı değerler gösterilmez.
- **Ayarlar:** dil, port, açılışta başlatma, yedek al / geri yükle.

Canlı görüntü yalnızca TV sekmesi açık ve görünürken, TV tek kamera gösterirken aktarılır; kutu
videoyu yeniden sıkıştırmaz. Bu sırada kameraya ikinci bir bağlantı açılır. H.265 yayını bazı
tarayıcılar oynatamaz; `rtsps` kameralarda canlı görüntü yoktur.

Kumanda, fare veya klavye de çalışır: yön tuşları seçer, OK tam ekran yapar, Geri döner,
Menü (veya OK'a uzun basış) ayarları açar.

## Güvenlik: bilmeniz gerekenler

- **Yönetim sayfasında şifre yoktur.** Evinizdeki ağa bağlanan herkes (misafirler ve ağdaki
  diğer cihazlar dahil) sayfayı açıp **kameraları izleyebilir** ve ayarları değiştirebilir. Sayfayı internete açmayın,
  modemde port yönlendirmesi yapmayın.
- Sayfa yalnızca yerel ağ adreslerine yanıt verir ve başka bir web sitesinin tarayıcınız
  üzerinden ayar değiştirmesini engeller.
- Kamera şifreleri kutuda Android Keystore anahtarıyla şifreli saklanır, sayfaya hiç geri
  gönderilmez ve yedek dosyasına yazılmaz.
- Sayfa HTTP kullanır: yazdığınız kamera şifresi, aynı ağı dinleyebilen biri tarafından görülebilir.
- `rtsps` yalnızca cihazın güvendiği bir sertifikayla çalışır; kameraların kendi imzaladığı
  sertifikalar reddedilir.

## Sorun giderme

| Belirti | Ne yapmalı |
|---|---|
| Sayfa açılmıyor | Telefon/bilgisayar kutuyla aynı ağda mı? Adres TV ekranında veya `adb shell ip addr`. |
| "Kameraya ulaşılamıyor" | Adres, port ve kameranın açık olduğunu kontrol edin; **test et** ayrıntıyı gösterir. |
| "Kullanıcı adı veya şifre yanlış" | Şifreyi yeniden yazın. Hesap kilitlenmesin diye deneme aralığı uzundur. |
| "Bu yayın çözülemiyor" | Kameranın alt akışını kullanın ya da çözünürlüğü/kodeki düşürün. |
| UDP seçiliyken görüntü yok | TCP seçin. UDP yanıt vermezse oynatıcı TCP'ye de düşebilir. |
| Kutu açılınca duvar gelmiyor | `kur.ps1`'i yeniden çalıştırın (izin komutunu yeniler). |
| "Güvenli mod" | Art arda üç çökme olmuş. Sorunlu kamerayı kapatın, sayfanın üstünden **Yayınları başlat**. |

## PTZ (kamera çevirme)

1. **Kameralar → kamerayı düzenle → ONVIF (PTZ):** o kameranın ONVIF IP adresi, portu, kullanıcı adı ve şifresi; **Bağlan**.
2. PTZ profili kendiliğinden seçilir (birden fazlaysa doğrusunu seçin); **Kaydet**.
3. **TV** sekmesinde kamerayı seçin: yön tekerleği, optik zoom, hız ve kayıtlı konumlar görünür.

Tekerleği bırakınca kamera durur; bağlantı koparsa kutu iki saniyede durdurma komutu gönderir.
Günlükler **Durum → Günlükler → İndir** ile alınır ve kutu yeniden başlasa da saklanır.

## Kaldırma

```powershell
powershell -ExecutionPolicy Bypass -File .\kur.ps1 -Kaldir
```

## Geliştirme

JDK 21 ve Android SDK (platform 37.0) gerekir. Canlı önizleme aktarıcısı derlenmiş olarak depodadır;
`relay/main.go` değişirse Go ile `relay/build.sh` çalıştırın.

```bash
./gradlew testDebugUnitTest assembleRelease
```

APK, depodaki herkese açık AOSP test anahtarıyla (`imza/aosp-testkey.p12`) imzalanır. Saklanacak
bir anahtar yoktur; bunun bedeli, herkesin bu uygulamanın yerine geçen bir güncelleme imzalayabilmesidir.
Yalnızca kendi derlediğiniz veya güvendiğiniz APK'yı kurun.
Donanım ölçüm aracı ayrı bir derlemedir (`assembleOlcum`,
[olcum/OLCUM.md](olcum/OLCUM.md)). Test sonuçları: [TEST_RAPORU.md](TEST_RAPORU.md).
Logo (mercek göz) ve eski seçenekler: [logo/](logo/). Web arayüzünün tuş kuralları: [docs/ARAYUZ.md](docs/ARAYUZ.md). Lisanslar: [LICENSES/](LICENSES/README.md).
