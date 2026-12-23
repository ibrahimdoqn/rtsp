# Test raporu (sürüm 1.0.1)

**Gerçek kutuda (Allwinner H313) hiçbir şey denenmedi.** Aşağıdaki emülatör sonuçları kutunun
donanım çözücüsü, 2K çıkışı, sıcaklığı veya başarımı hakkında bir şey kanıtlamaz.

## Birim ve entegrasyon testleri (geliştirme bilgisayarı)

`./gradlew testDebugUnitTest`: tümü geçti. Kapsam: RTSP adres ayrıştırma (özel karakterler),
maskeleme, bekleme süreleri, donma algılama, düzen ve gezinme, veri geçişi ve bozuk dosya,
şifreleme, yedek, çökme koruması, yerel ağ / Host denetimi, SPS okuma, Basic/Digest bağlantı testi
(sahte RTSP sunucusu), yönetim sunucusu (gerçek soket; şifre hiçbir yanıtta yok).

## Android 10 (API 29) x86_64 emülatörü, donanım hızlandırmasız, yazılım çözücü

Sahte kameralar: MediaMTX 1.23.0 + FFmpeg; emülatör yavaş olduğundan 480x270, 5 fps.

| Senaryo | Sonuç |
|---|---|
| Boş ekran: adres ve QR | geçti |
| Web'den kamera ekleme, bağlantı testi (çözünürlük, kodek, fps) | geçti |
| H.264 ve H.265 oynatma, 4'lü ızgarada dört ayrı video katmanı | geçti (H.265 emülatörde çok yavaş) |
| Özel karakterli şifreyle kamera; yanlış şifre iletisi | geçti |
| Web'den tam ekran, sonraki, duvara dönüş, sayfa, düzen, TV'de açma | geçti |
| Silme ve geri alma, sırayla gezme, İngilizce, TV ayar listesi | geçti |
| Kameralar kapatılıp açılınca kendiliğinden dönüş | geçti |
| Yeniden başlatma sonrası kendiliğinden açılış | geçti |
| Port değişimi, güvenli mod ve web'den çıkış | geçti |
| 1.0.1: web'den tek dokunuşla istenen kameraya geçiş (tek kamera düzeni) | geçti |
| 1.0.1: Ana ekran / Geri ile çıkınca, süreç sonlanınca ve güncellemeden sonra kapalı kalıyor | geçti |
| Web sayfası: açık/koyu tema, 390 px telefon (taşma yok, konsol hatası yok) | geçti |

Yukarıdaki senaryolar hata ayıklama derlemesiyle yapıldı. İmzalı APK ayrıca emülatöre kuruldu: web'den
kamera ekleme, bağlantı testi, oynatma ve durum sayfası geçti; çökme yok, günlükte şifre yok.

## Kabul ölçütleri (gerçek kutu)

| Ölçüt | Durum |
|---|---|
| 1080p / 2K / 4K H.264 ve H.265 donanımla açılıyor | denenmedi |
| 2K yayın 2K çıkışta birebir | denenmedi |
| Dört alt akış aynı anda; ana akış sınırı | denenmedi |
| Ekleme, düzenleme, silme, sıralama TV'ye anında yansıyor | denenmedi (emülatörde geçti) |
| Kablo çekilip takılınca yayın dönüyor | denenmedi |
| Fişten çekme ve 2K geçişi sonrası kameralar dokunmadan geliyor | denenmedi |
| 8 saatte çökme ve bellek artışı yok | denenmedi (`olcum/uzun_test.ps1`) |
| 2K tek yayında en sıcak bölge < 80 °C | denenmedi |
| Günlük ve API yanıtlarında şifre yok | birim testlerinde geçti; kutuda denenmedi |

## Betikler

`kur.ps1`, `olcum/olcum.ps1`, `olcum/uzun_test.ps1` PowerShell 7.7 (Linux) ve sahte `adb` ile
çalıştırıldı. Windows PowerShell 5.1, araç indirme ve gerçek `adb` ile denenmedi.

## Bilinen sınırlar ve sapmalar

- İstek üzerine yönetim sayfasında şifre ve kurulum kodu yok; bu yüzden yedeğe şifre ekleme de yok.
- Sıcaklık, cihaz izin vermiyorsa "Bilinmiyor" görünür. Allwinner kutuda HDMI çıkışı "Bilinmiyor" yazar.
- Donanım çözücünün açamadığı yayında Media3 anlaşılmaz bir hata verir; uygulama bunu
  "Bu yayın çözülemiyor" olarak gösterir (kutuda denenmedi).
