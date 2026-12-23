# 1. aşama ölçümü (yaklaşık 15 dakika)

Kutunun donanım çözücüsünü ölçer: 1080p, 2K ve 4K (H.264/H.265), dört alt akış, 2'li ve 4'lü ana akış.
Sahte kameralar bu bilgisayarda çalışır; gerçek kamera gerekmez.

## Önce

- Bilgisayar kutuyla aynı ağda olsun (mümkünse kablolu).
- Kutuyu 2K (2560x1440) çıkışta kullanın.
- Zip'i bir klasöre açın.

## Çalıştırma (PowerShell, o klasörde)

```powershell
powershell -ExecutionPolicy Bypass -File .\olcum.ps1
```

- Eksik araç varsa (adb, ffmpeg, MediaMTX) sorar ve yalnızca `araclar\` klasörüne indirir.
- İlk çalıştırmada test videolarını üretir; bu birkaç dakika sürebilir.
- Windows güvenlik duvarı MediaMTX için sorarsa **Özel ağ** için izin verin.
- Kutuda "USB hata ayıklamaya izin ver" penceresi çıkarsa onaylayın.
- Her senaryodan sonra ekrana bakıp Enter'a basın; sorun varsa ne gördüğünüzü yazın.
- Bitince `sonuclar\...zip` dosyasını gönderin.

Kendi kameranızı da denemek için:

```powershell
powershell -ExecutionPolicy Bypass -File .\olcum.ps1 -Yalniz hicbiri -GercekKamera
```

Adres gizli girilir. Sonuçlarda kullanıcı adı ve şifre maskelenir; yine de zip'i göndermeden bakabilirsiniz.

## Kutuda ne yapar

Yalnızca `tr.nobet.tv.olcum` uygulamasını kurar, başlatır ve durdurur; `logcat` tamponunu temizler.
Diğer komutlar okuma komutudur. Sistem bölümlerine, 2K uygulamasına ve ADB ayarlarına dokunmaz.

Kaldırmak için:

```powershell
.\araclar\adb\platform-tools\adb.exe -s 192.168.30.116:5555 uninstall tr.nobet.tv.olcum
```

(adb sisteminizde zaten kuruluysa `adb` yazmanız yeterli.)
