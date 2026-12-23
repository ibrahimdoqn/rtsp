# Test raporu

## Geliştirme bilgisayarında doğrulanan (kutunun donanımını kanıtlamaz)

- Birim testleri: maskeleme ve düzen hesapları.
- Ölçüm ekranı Robolectric (API 29 taklidi) ile açılıp kapanıyor; günlükte şifre yok.
- Media3 1.11.2, MediaMTX 1.23.0 üzerindeki on sahte yayının (H.264/H.265; 360p, 1080p25, 1440p20,
  2160p15, 2160p25) RTSP açıklamasını doğru kodek ve çözünürlükle okuyor. Kare çözme denenmedi.
- `olcum.ps1`, PowerShell 7.7 (Linux) ve sahte bir `adb` ile çalıştırıldı. Windows PowerShell 5.1,
  araç indirme adımı ve gerçek `adb` ile denenmedi.

## Gerçek kutuda

| Ölçüt | Sonuç |
|---|---|
| 1080p / 2K / 4K H.264 ve H.265 donanımla açılıyor | denenmedi |
| 2K yayın 2K çıkışta birebir | denenmedi |
| Dört alt akış aynı anda; ana akış sınırı | denenmedi |
| 2K tek yayında en sıcak bölge < 80 °C | denenmedi |

## Bilinen not

Donanım çözücünün desteklemediği bir yayında Media3, `ERROR_CODE_UNSPECIFIED`
(`NullPointerException`, `RtspClient.startPlayback`) verebiliyor. 2. aşamada bu durum
"Bu yayın çözülemiyor" iletisine çevrilecek.
