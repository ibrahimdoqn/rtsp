<#
  Nöbet 1. aşama ölçümü.
  Sahte kameraları bu bilgisayarda açar, ölçüm APK'sını kutuya kurar, senaryoları sırayla oynatır
  ve sonuçları sonuclar\ altına zip olarak yazar. Kutuda yalnızca kendi uygulamasını kurar/başlatır;
  diğer tüm komutlar okuma komutudur.

  Çalıştırma:  powershell -ExecutionPolicy Bypass -File .\olcum.ps1
#>
param(
  [string]$Kutu = "192.168.30.116:5555",
  [string]$BilgisayarIP = "",
  [int]$Sure = 40,
  [string]$Apk = "",
  [string]$Yalniz = "",          # yalnızca adı bu ifadeye uyan senaryolar (ör. 1440)
  [switch]$Sormadan,             # görüntü hakkında soru sorma
  [switch]$GercekKamera,         # sonunda kendi kameranın adresini de dene
  [switch]$YalnizYayin           # kutuya dokunma, yalnızca sahte kameraları aç
)

$ErrorActionPreference = "Stop"
$Kok = $PSScriptRoot
$Araclar = Join-Path $Kok "araclar"
$Videolar = Join-Path $Kok "videolar"
$Paket = "tr.nobet.tv.olcum"
$PencereAdi = "$Paket/tr.nobet.tv.measure.MeasureActivity"
$Windows = ($env:OS -eq "Windows_NT")
$Utf8 = New-Object System.Text.UTF8Encoding($false)

function Bul-Arac([string]$ad) {
  $exe = if ($Windows) { "$ad.exe" } else { $ad }
  if (Test-Path $Araclar) {
    $yerel = Get-ChildItem -Path $Araclar -Recurse -Filter $exe -File -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($yerel) { return $yerel.FullName }
  }
  $cmd = Get-Command $ad -CommandType Application -ErrorAction SilentlyContinue | Select-Object -First 1
  if ($cmd) { return $cmd.Source }
  return $null
}

$Kaynaklar = @{
  adb      = "https://dl.google.com/android/repository/platform-tools-latest-windows.zip"
  ffmpeg   = "https://www.gyan.dev/ffmpeg/builds/ffmpeg-release-essentials.zip"
  mediamtx = "https://github.com/bluenviron/mediamtx/releases/download/v1.23.0/mediamtx_v1.23.0_windows_amd64.zip"
}

function Hazirla-Araclar([string[]]$adlar) {
  $eksik = @($adlar | Where-Object { -not (Bul-Arac $_) })
  if ($eksik.Count -gt 0) {
    Write-Host "`nEksik araçlar:" -ForegroundColor Yellow
    $eksik | ForEach-Object { Write-Host "  $_  <-  $($Kaynaklar[$_])" }
    Write-Host "Bunlar yalnızca $Araclar klasörüne açılır; sisteme kurulum yapılmaz (ffmpeg yaklaşık 100 MB)."
    if ((Read-Host "İndirilsin mi? (E/H)") -notmatch '^[eEyY]') { throw "Araçlar eksik, durduruldu." }
    New-Item -ItemType Directory -Force -Path $Araclar | Out-Null
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
    $ProgressPreference = "SilentlyContinue"
    foreach ($ad in $eksik) {
      Write-Host "İndiriliyor: $ad"
      $zip = Join-Path $Araclar "$ad.zip"
      Invoke-WebRequest -UseBasicParsing -Uri $Kaynaklar[$ad] -OutFile $zip
      Expand-Archive -Path $zip -DestinationPath (Join-Path $Araclar $ad) -Force
      Remove-Item $zip
    }
  }
}

# ---------------------------------------------------------------- videolar
$VideoListesi = @()
foreach ($kodek in "h264", "h265") {
  foreach ($v in @(
      @("360p", "640x360", 20, "600k"),
      @("1080p25", "1920x1080", 25, "5M"),
      @("1440p20", "2560x1440", 20, "8M"),
      @("2160p15", "3840x2160", 15, "12M"),
      @("2160p25", "3840x2160", 25, "16M"))) {
    $VideoListesi += [pscustomobject]@{ Ad = "${kodek}_$($v[0])"; Kodek = $kodek; Boyut = $v[1]; Fps = $v[2]; Hiz = $v[3] }
  }
}

function Uret-Videolar([string]$ffmpeg) {
  New-Item -ItemType Directory -Force -Path $Videolar | Out-Null
  foreach ($v in $VideoListesi) {
    $dosya = Join-Path $Videolar "$($v.Ad).mp4"
    if (Test-Path $dosya) { continue }
    Write-Host "Test videosu üretiliyor (bir kez): $($v.Ad)"
    $gop = $v.Fps * 2
    $ortak = @("-hide_banner", "-loglevel", "error", "-y",
      "-f", "lavfi", "-i", "testsrc2=size=$($v.Boyut):rate=$($v.Fps)", "-t", "20",
      "-vf", "noise=alls=8:allf=t,format=yuv420p", "-b:v", $v.Hiz, "-maxrate", $v.Hiz, "-bufsize", $v.Hiz, "-g", "$gop", "-bf", "0")
    if ($v.Kodek -eq "h264") { $kod = @("-c:v", "libx264", "-preset", "veryfast") }
    else { $kod = @("-c:v", "libx265", "-preset", "superfast", "-x265-params", "bframes=0:keyint=${gop}:repeat-headers=1:log-level=error") }
    $gecici = "$dosya.tmp.mp4"
    & $ffmpeg @ortak @kod $gecici
    if ($LASTEXITCODE -ne 0) { throw "ffmpeg $($v.Ad) üretemedi." }
    Move-Item -Force $gecici $dosya
  }
}

function Yaz-MediaMtxAyari([string]$ffmpeg) {
  $ff = $ffmpeg -replace '\\', '/'
  $s = @("logLevel: warn", "rtspAddress: :8554", "rtmp: no", "hls: no", "webrtc: no", "srt: no", "moq: no", "paths:")
  foreach ($v in $VideoListesi) {
    $s += "  $($v.Ad):"
    $s += "    runOnDemand: '`"$ff`" -hide_banner -loglevel error -re -stream_loop -1 -i videolar/$($v.Ad).mp4 -c copy -f rtsp -rtsp_transport tcp rtsp://127.0.0.1:8554/$($v.Ad)'"
    $s += "    runOnDemandRestart: yes"
    $s += "    runOnDemandStartTimeout: 20s"
  }
  $yol = Join-Path $Kok "mediamtx.yml"
  [IO.File]::WriteAllText($yol, ($s -join "`n") + "`n", $Utf8)
  return $yol
}

# ---------------------------------------------------------------- senaryolar
function S($ad, $duzen, [string[]]$yayinlar) { [pscustomobject]@{ Ad = $ad; Duzen = $duzen; Yayinlar = $yayinlar } }
$Senaryolar = @()
foreach ($c in "h264", "h265") {
  foreach ($r in "1080p25", "1440p20", "2160p15", "2160p25") { $Senaryolar += S "tek_${c}_$r" "SINGLE" @("${c}_$r") }
}
foreach ($c in "h264", "h265") { $Senaryolar += S "dortlu_alt_$c" "QUAD" (@("${c}_360p") * 4) }
foreach ($c in "h264", "h265") {
  $Senaryolar += S "ikili_1080p_$c" "DUAL" (@("${c}_1080p25") * 2)
  $Senaryolar += S "dortlu_1080p_$c" "QUAD" (@("${c}_1080p25") * 4)
}
$Senaryolar += S "bir_arti_uc" "ONE_PLUS_THREE" @("h264_1080p25", "h264_360p", "h264_360p", "h264_360p")
if ($Yalniz) { $Senaryolar = @($Senaryolar | Where-Object { $_.Ad -match $Yalniz }) }

function Ortalama($sayilar) { if ($sayilar.Count -eq 0) { return 0 } ($sayilar | Measure-Object -Average).Average }

# Günlük satırlarından senaryo özeti çıkarır.
function Ozetle($senaryo, [string[]]$satirlar, [string]$sicaklik, [string]$katman, [string]$gozlem) {
  $olaylar = @()
  foreach ($satir in $satirlar) {
    $i = $satir.IndexOf('{')
    if ($i -ge 0) { try { $olaylar += $satir.Substring($i) | ConvertFrom-Json } catch {} }
  }
  $cikti = @("== $($senaryo.Ad)")
  for ($k = 0; $k -lt $senaryo.Yayinlar.Count; $k++) {
    $ist = @($olaylar | Where-Object { $_.kind -eq "stats" -and $_.tile -eq $k })
    $hata = @($olaylar | Where-Object { $_.kind -eq "error" -and $_.tile -eq $k })
    $ilk = @($olaylar | Where-Object { $_.kind -eq "firstFrame" -and $_.tile -eq $k })
    $son = if ($ist.Count) { $ist[-1] } else { $null }
    # İlk örnek açılış süresini içerir, ortalamaya katılmaz.
    $fps = [math]::Round((Ortalama @($ist | Select-Object -Skip 1 | ForEach-Object { $_.fps })), 1)
    $metin = "  [$k] $($senaryo.Yayinlar[$k]): "
    if ($son) { $metin += "$($son.width)x$($son.height) $($son.decoder) ort.fps=$fps dusen=$($son.dropped)" } else { $metin += "ölçüm yok" }
    if ($ilk.Count) { $metin += " ilkKare=$($ilk[0].ms)ms" } else { $metin += " İLK KARE GELMEDİ" }
    if ($hata.Count) { $metin += " HATA=$($hata[0].code) $($hata[0].detail)" }
    $cikti += $metin
  }
  $isilar = @([regex]::Matches($sicaklik, '(?m)^\s*(\d{4,6})\s*$') | ForEach-Object { [int]$_.Groups[1].Value / 1000 })
  if ($isilar.Count) { $cikti += "  en sıcak bölge: $(($isilar | Measure-Object -Maximum).Maximum) C" }
  $cikti += @($katman -split "`n" | Where-Object { $_ -match 'crop\[' } | ForEach-Object { "  katman: $($_.Trim())" })
  if ($gozlem) { $cikti += "  gözlem: $gozlem" }
  return $cikti
}

# ---------------------------------------------------------------- çalıştır
$gerekli = @("ffmpeg", "mediamtx")
if (-not $YalnizYayin) { $gerekli += "adb" }
Hazirla-Araclar $gerekli
$ffmpeg = Bul-Arac "ffmpeg"
$mediamtx = Bul-Arac "mediamtx"
Uret-Videolar $ffmpeg
$ayar = Yaz-MediaMtxAyari $ffmpeg

$mtx = Start-Process -FilePath $mediamtx -ArgumentList "`"$ayar`"" -WorkingDirectory $Kok -PassThru -NoNewWindow
try {
  Start-Sleep -Seconds 2
  if ($mtx.HasExited) { throw "MediaMTX açılamadı (8554 portu dolu olabilir)." }

  if ($YalnizYayin) {
    Write-Host "Yayınlar açık: rtsp://<bu-bilgisayar>:8554/h264_1080p25 ... Bitirmek için Enter."
    [void](Read-Host)
    return
  }

  $adb = Bul-Arac "adb"
  if (-not $Apk) { $Apk = Join-Path $Kok "nobet-olcum.apk" }
  if (-not (Test-Path $Apk)) { throw "APK bulunamadı: $Apk" }

  if (-not $BilgisayarIP) {
    $hedef = ($Kutu -split ':')[0]
    $udp = New-Object System.Net.Sockets.UdpClient
    $udp.Connect($hedef, 9)
    $BilgisayarIP = $udp.Client.LocalEndPoint.Address.ToString()
    $udp.Close()
  }
  Write-Host "Bilgisayarın adresi: $BilgisayarIP  (Windows güvenlik duvarı sorarsa 'Özel ağ' için izin ver.)"

  $ErrorActionPreference = "Continue"   # adb'nin hata akışı betiği kesmesin
  function Kutuda([string]$komut) { (& $adb -s $Kutu shell $komut 2>&1 | Out-String) -replace "`r", "" }

  & $adb connect $Kutu | Out-Host
  if ((Kutuda "echo tamam") -notmatch "tamam") { throw "Kutuya bağlanılamadı. 'adb devices' çıktısına bak; kutuda izin penceresi çıkmış olabilir." }

  $kurulum = (& $adb -s $Kutu install -r $Apk 2>&1 | Out-String)
  if ($kurulum -notmatch "Success") { throw "Kurulum başarısız:`n$kurulum`nİmza uyuşmazlığıysa: adb -s $Kutu uninstall $Paket" }

  $sonuc = Join-Path (Join-Path $Kok "sonuclar") (Get-Date -Format "yyyyMMdd-HHmmss")
  New-Item -ItemType Directory -Force -Path $sonuc | Out-Null
  $ozet = @()
  [IO.File]::WriteAllText((Join-Path $sonuc "cihaz.txt"),
    (Kutuda "getprop ro.product.model; getprop ro.build.version.sdk; wm size; dumpsys display | grep -m 5 -i mBaseDisplayInfo; cat /proc/meminfo | head -3"), $Utf8)

  $liste = @($Senaryolar)
  if ($GercekKamera) { $liste += S "gercek_kamera" "SINGLE" @("(kendi kameran)") }
  $n = 0
  foreach ($s in $liste) {
    $n++
    if ($s.Ad -eq "gercek_kamera") {
      Write-Host "`nKameranın tam RTSP adresi (rtsp://kullanici:sifre@ip:554/yol). Diske yazılmaz."
      $gizli = Read-Host "Adres" -AsSecureString
      $adresler = (New-Object System.Net.NetworkCredential("", $gizli)).Password
    } else {
      $adresler = ($s.Yayinlar | ForEach-Object { "rtsp://${BilgisayarIP}:8554/$_" }) -join "`n"
    }
    $b64 = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes($adresler))
    Write-Host "`n[$n/$($liste.Count)] $($s.Ad) ($Sure sn)" -ForegroundColor Cyan
    [void](Kutuda "am force-stop $Paket")
    [void](& $adb -s $Kutu logcat -c 2>&1)
    $basla = Kutuda "am start -n $PencereAdi --es scenario $($s.Ad) --es layout $($s.Duzen) --es transport tcp --es urls $b64"
    if ($basla -match "Error") { throw "Uygulama başlatılamadı:`n$basla" }
    Start-Sleep -Seconds $Sure

    $katman = Kutuda "su 0 cat /sys/class/disp/disp/attr/sys"
    $sicaklik = Kutuda "cat /sys/class/thermal/thermal_zone*/temp"
    $sistem = Kutuda "top -b -n 1 -m 8; dumpsys meminfo $Paket"
    $yuzey = Kutuda "dumpsys SurfaceFlinger"
    $gozlem = ""
    if (-not $Sormadan) { $gozlem = Read-Host "Görüntü düzgünse Enter; değilse ne gördüğünü yaz (siyah, yeşil, takılıyor, bulanık...)" }
    $satirlar = @(& $adb -s $Kutu logcat -d -s "NobetOlcum:I" 2>&1 | ForEach-Object { "$_" })
    $dosyalar = @{ "gunluk" = ($satirlar -join "`n"); "katman" = $katman; "sicaklik" = $sicaklik; "sistem" = $sistem; "surfaceflinger" = $yuzey }
    # Gerçek kamerada genel sistem günlüğü alınmaz: adres başka bileşenlerce yazılmış olabilir.
    if ($s.Ad -ne "gercek_kamera") {
      $dosyalar["uyarilar"] = (@(& $adb -s $Kutu logcat -d -t 400 "*:W" 2>&1 | ForEach-Object { "$_" }) -join "`n")
    }
    foreach ($d in $dosyalar.Keys) { [IO.File]::WriteAllText((Join-Path $sonuc "$($s.Ad).$d.txt"), [string]$dosyalar[$d], $Utf8) }

    $bu = Ozetle $s $satirlar $sicaklik $katman $gozlem
    $bu | ForEach-Object { Write-Host $_ }
    $ozet += $bu
    [IO.File]::WriteAllText((Join-Path $sonuc "ozet.txt"), ($ozet -join "`n") + "`n", $Utf8)
    [void](Kutuda "am force-stop $Paket")
  }

  Compress-Archive -Path (Join-Path $sonuc "*") -DestinationPath "$sonuc.zip" -Force
  Write-Host "`nBitti. Bana şu dosyayı gönder: $sonuc.zip" -ForegroundColor Green
}
finally {
  if ($mtx -and -not $mtx.HasExited) { Stop-Process -Id $mtx.Id -Force }
}
