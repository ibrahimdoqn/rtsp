# Test raporu (sürüm 1.14.0)

**Gerçek kutuda (Allwinner H313) yalnızca "gerçek kutu" diye belirtilen sonuçlar ölçüldü;** bunlar
kullanıcının gönderdiği çıktı, fotoğraf ve ekran görüntülerine dayanır. Emülatör sonuçları kutunun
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
| 1.1.0: canlı önizleme (H.264, özel karakterli şifre), sekme değişince aktarıcının kapanması | geçti |
| 1.1.0: fareyle zoom, kaydırma, sağ tıkla sıfırlama; TV'de aynı bölgenin büyümesi | geçti |
| 1.1.0: H.265 oynatamayan tarayıcıda açıklama | geçti |
| 1.1.1: önizleme yalnızca TV oynatırken açılıyor; TV yayın hatası ayrıntısıyla günlüğe yazılıyor | geçti |
| 1.2.0: düzen haritası, resimli düzen seçici, telefon formu (320/360 px dokunma taklidi, sahte API) | geçti |
| 1.2.1: yayın tek sayfaya (son açılan), akışları yenileme, ayardan en fazla zoom (emülatör, iki tarayıcı) | geçti |
| 1.2.2: düzen haritasında hata durumu, diske yazılan günlük | geçti |
| 1.3.0: ONVIF PTZ (sahte ONVIF aygıtı ve emülatör; gerçek kamerada denenmedi) | geçti |
| 1.3.1: ONVIF bilgileri kamera başına (sahte ONVIF aygıtı ve emülatör) | geçti |
| 1.3.2: web arayüzü hizalama; telefon ve bilgisayar boyutunda 40 işlev (sahte kutuyla, tarayıcıda) | geçti |
| 1.4.0: yeni tuş tasarımı (40 işlev, telefon ve bilgisayar boyutu) ve yeni logo (emülatör) | geçti |
| 1.4.1: logo ana sayfa tuşu, pencerede kaydırma çubuğu gizli (tarayıcıda) | geçti |
| 1.4.2: mavi tuşlar iOS 6 parlaklığında (tarayıcıda) | geçti |
| 1.4.3: PTZ hız ayarı ve dijital zoom kaldırıldı, düz logo; 36 işlev (sahte kutuyla, tarayıcıda) | geçti |
| 1.5.0: PTZ ve zoom anahtarları (birim testi ve tarayıcı) | geçti |
| 1.6.0: Durum sayfasında ağ ve işlemci bilgileri (emülatör; Wi-Fi sinyali ve çekirdek hızı emülatörde yok) | geçti |
| 1.7.0: yeni PTZ paneli, PTZ anahtarları kaldırıldı; 38 işlev (sahte kutuyla, tarayıcıda) | geçti |
| 1.7.1: 1.7.0 ile aynı kod, yalnızca sürüm numarası yükseltildi (birim testleri, derleme) | geçti |
| 1.7.2: zoom 0,5 adımları, fare tekerleği dahil (sahte kutu, tarayıcı) | geçti |
| 1.7.3: tekerlekle zoom imlece ortalanıyor, kenarda boşluk kalmıyor (sahte kutu, tarayıcı) | geçti |
| 1.10.0: ızgara birleştirme, iki yayın doğru çiziliyor, TV ekranı kapatılıp açılınca yeniden oynuyor (emülatör) | geçti |
| 1.10.0: kutunun birleştirilmiş yüzeyi donanımda göstermesi | kutuda ölçülecek |
| 1.10.0: kutuda 4 yayında ekran gidiyor, 2 yayında çiziyor (kullanıcı) | kaldı |
| 1.10.1: çizim saniyede 15 ile sınırlandı (derleme, birim testleri) | kutuda ölçülecek |
| 1.10.1: kutuda 2560x1440 yüzey bozuk görünüyor (kullanıcı fotoğrafı) | kaldı |
| 1.10.2: yüzey 1920x1080, kutuda 4'lü ızgara tek katman, HWC_LAYER, ekrana 2560x1440 (kullanıcı ölçtü) | geçti |
| 1.10.2: uzun süreli sıcaklık ve akıcılık | ölçülecek |
| 1.10.3: çizim sınırı kaldırıldı (derleme, birim testleri) | kutuda ölçülecek |
| 1.10.4: yüzey 2048x1152, kutuda HWC_LAYER, fb 2048x1152, ekrana 2560x1440 (kullanıcı ölçtü) | geçti |
| 1.10.4: görüntünün bozulmasız olduğu, uzun süreli sıcaklık | doğrulanacak |
| 1.10.5: yüzey çözünürlüğü ayardan seçiliyor (birim testi, derleme, tarayıcı) | geçti |
| 1.10.5: kutuda 1080p, 1152p, 4K temiz; 1440p bozuk (kullanıcı) | 1440p kaldı |
| 1.10.6: kutuda 2544x1431 ızgara temiz (kullanıcı) | geçti |
| 1.10.6: birleştirilmiş ızgarada sıcaklık 85–90 °C (kullanıcı; sınır 80) | kaldı |
| 1.10.7: kare hızı ve çözünürlük seçimi (birim testi, derleme, tarayıcı) | geçti; sıcaklığa etkisi ölçülecek |
| 1.10.8: "Izgara GPU Çizimi" Deneysel başlığında; seçenekler açınca çıkıyor (tarayıcı) | geçti |
| Teşhis 2544 / 2560: ekran görüntüleri temiz, katman yolu aynı (HWC_LAYER), çekirdek kaydında ekran hatası yok; bozulma görüntü üretildikten sonra, ekran çıkışında | bilgi |
| 1.10.9: 1440p için üç deneme yöntemi (derleme, birim testleri, lint; emülatörde denenemedi) | kutuda ölçülecek |
| 1.11.0: taşırmalı (2562x1442) yöntemi (derleme, birim testleri) | kutuda ölçülecek |
| 1.10.9 ve 1.11.0: Ayarlar sekmesi açılmıyordu (kullanıcı) | kaldı |
| 1.11.1: dört sekme açılıyor, yöntem seçimi TR/EN (tarayıcı, sahte kutu) | geçti |
| 1.11.1: kutuda 2560x1440 "Saydamlıksız" ve "16 bit" temiz (kullanıcı); Saydamlıksız ölçümü: kaynak 2560x1440, HWC_LAYER | geçti |
| 1.11.2: yüzey türü (Normal, Saydamlıksız) her çözünürlükte; diğer denemeler kaldırıldı (birim testleri, lint, tarayıcı) | geçti |
| 1.11.3: 1431p kaldırıldı; eski 2544 seçimi 2560 sayılır (birim testleri, tarayıcı) | geçti |
| 1.11.3: kutuda 37 dk çalışmada 73 °C, dört yayın, yeniden bağlanma yok (kullanıcı ekran görüntüsü) | geçti |
| 1.11.5: kare hızında "Native" (ekran hızı) seçeneği (birim testleri, tarayıcı) | geçti; kutuda ölçülecek |
| Kutuda canlı gecikme 3–5 sn, iVMS-4200 yaklaşık 1 sn (kullanıcı, 1.11.x) | kaldı |
| 1.12.0: geride kalınca hızlanıp yetişme, birleştiricide kare hemen alınıyor (birim testi, derleme, lint; emülatörde denenemedi) | kutuda ölçülecek |
| 1.13.0: üç oynatma yöntemi (hemen göster, hızlanıp yetiş, libVLC); derleme, birim testleri, lint, ayar sayfası tarayıcıda. Hiçbir yöntem oynatılarak denenmedi (emülatör açılmadı) | kutuda ölçülecek |
| 1.13.1: Oynatıcı (ExoPlayer, VLC) ve ona uyan yöntem listesi (birim testleri, tarayıcı); oynatma denenmedi | kutuda ölçülecek |
| 1.13.1 kutuda: VLC çalışmadı; ExoPlayer ile gecikme sorunu çözüldü (kullanıcı; yöntem ve süre bildirilmedi) | ExoPlayer geçti, VLC kaldı |
| 1.14.0: VLC kaldırıldı; kayıtlı VLC seçimi kameraları silmeden varsayılana döner (birim testi, tarayıcı) | geçti; kutuda ölçülecek |
| 1.14.0 kutuda (fanlı, Native kare hızı): dört yayın, 58 °C, işlemci %51, yeniden bağlanma ve düşen kare 0, 4 dk (kullanıcı ekran görüntüsü) | geçti; uzun süre ölçülecek |
| 1.1.0: yeni arayüz (açılır liste, kamera formu, silme/geri alma, yedek), 390 px telefonda taşma yok | geçti |
| 1.0.1: Ana ekran / Geri ile çıkınca, süreç sonlanınca ve güncellemeden sonra kapalı kalıyor | geçti |
| Web sayfası: açık/koyu tema, 390 px telefon (taşma yok, konsol hatası yok) | geçti |

Yukarıdaki senaryolar hata ayıklama derlemesiyle yapıldı. İmzalı APK ayrıca emülatöre kuruldu: web'den
kamera ekleme, bağlantı testi, oynatma ve durum sayfası geçti; çökme yok, günlükte şifre yok.

## Kabul ölçütleri (gerçek kutu)

| Ölçüt | Durum |
|---|---|
| 1080p / 2K / 4K H.264 ve H.265 donanımla açılıyor | 720p ve 2560x1440 H.264 geçti (1.11.3); 4K ve H.265 denenmedi |
| 2K yayın 2K çıkışta birebir | tek kamera tam ekranda ölçüldü, geçti |
| Dört alt akış aynı anda; ana akış sınırı | üç 720p + bir 1440p birlikte geçti (37 dk); sınır ölçülmedi |
| Ekleme, düzenleme, silme, sıralama TV'ye anında yansıyor | denenmedi (emülatörde geçti) |
| Kablo çekilip takılınca yayın dönüyor | denenmedi |
| Fişten çekme ve 2K geçişi sonrası kameralar dokunmadan geliyor | denenmedi |
| 8 saatte çökme ve bellek artışı yok | geçti: 1.14.0 ile 2 gün kesintisiz, uygulama belleği 61 MB, 58 °C; her kamerada 3 yeniden bağlanma, düşen kare 4–28 (kullanıcı ekran görüntüsü) |
| 2K tek yayında en sıcak bölge < 80 °C | tek yayın denenmedi; dört yayında 73 °C (37 dk), önceki bir sürümde 85–90 °C |
| Günlük ve API yanıtlarında şifre yok | birim testlerinde geçti; kutuda denenmedi |

## Canlı önizleme aktarıcısı

armeabi-v7a derlemesi (kutunun mimarisi) `qemu-arm` altında sahte kameradan geçerli MP4 üretti;
Android üzerinde yalnızca x86_64 derlemesi çalıştırıldı. Kutuda çalışması, işlemci/bellek yükü,
TV'de zoom'un donanım çözücüyle davranışı, H.265 önizleme ve telefonda dokunma hareketleri
**denenmedi**. Emülatör dört yazılım çözücüyle çok yavaşladı (sayfa yanıtları onlarca saniye);
tek kamerayla 0,3 saniyeye döndü.

## Betikler

`kur.ps1`, `olcum/olcum.ps1`, `olcum/uzun_test.ps1` PowerShell 7.7 (Linux) ve sahte `adb` ile
çalıştırıldı. `kur.ps1` kullanıcının Windows bilgisayarında gerçek `adb` ile kurulum yaptı;
ölçüm betikleri ve araç indirme orada denenmedi.

## Bilinen sınırlar ve sapmalar

- İstek üzerine yönetim sayfasında şifre ve kurulum kodu yok; bu yüzden yedeğe şifre ekleme de yok.
- Sıcaklık, cihaz izin vermiyorsa "Bilinmiyor" görünür. Allwinner kutuda HDMI çıkışı "Bilinmiyor" yazar.
- Donanım çözücünün açamadığı yayında Media3 anlaşılmaz bir hata verir; uygulama bunu
  "Bu yayın çözülemiyor" olarak gösterir (kutuda denenmedi).
