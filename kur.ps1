<#
  Nöbet'i kutuya bilgisayardan kurar ve başlatır. Kumanda gerekmez.

    powershell -ExecutionPolicy Bypass -File .\kur.ps1            kur / güncelle ve başlat
    powershell -ExecutionPolicy Bypass -File .\kur.ps1 -Kaldir    kutudan kaldır

  Kutuda yalnızca tr.nobet.tv uygulamasına dokunur.
#>
param(
  [string]$Kutu = "192.168.30.116:5555",
  [switch]$Kaldir
)

$ErrorActionPreference = "Continue"
$Paket = "tr.nobet.tv"
$Kok = $PSScriptRoot
$Araclar = Join-Path $Kok "araclar"

function Bul-Adb {
  $exe = if ($env:OS -eq "Windows_NT") { "adb.exe" } else { "adb" }
  if (Test-Path $Araclar) {
    $yerel = Get-ChildItem -Path $Araclar -Recurse -Filter $exe -File -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($yerel) { return $yerel.FullName }
  }
  $cmd = Get-Command adb -CommandType Application -ErrorAction SilentlyContinue | Select-Object -First 1
  if ($cmd) { return $cmd.Source }
  $url = "https://dl.google.com/android/repository/platform-tools-latest-windows.zip"
  Write-Host "adb bulunamadı. Google'dan indirilip yalnızca $Araclar klasörüne açılacak:`n  $url"
  if ((Read-Host "İndirilsin mi? (E/H)") -notmatch '^[eEyY]') { throw "adb olmadan kurulamaz." }
  New-Item -ItemType Directory -Force -Path $Araclar | Out-Null
  [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
  $ProgressPreference = "SilentlyContinue"
  $zip = Join-Path $Araclar "adb.zip"
  Invoke-WebRequest -UseBasicParsing -Uri $url -OutFile $zip
  Expand-Archive -Path $zip -DestinationPath (Join-Path $Araclar "adb") -Force
  Remove-Item $zip
  return (Get-ChildItem -Path $Araclar -Recurse -Filter $exe -File | Select-Object -First 1).FullName
}

$adb = Bul-Adb
function Kutuda([string]$komut) { (& $adb -s $Kutu shell $komut 2>&1 | Out-String).Trim() }

& $adb connect $Kutu | Out-Host
if ((Kutuda "echo tamam") -notmatch "tamam") {
  throw "Kutuya bağlanılamadı ($Kutu). Kutunun açık ve aynı ağda olduğunu kontrol edin."
}

if ($Kaldir) {
  & $adb -s $Kutu uninstall $Paket | Out-Host
  return
}

$apk = Get-ChildItem -Path $Kok -Filter "nobet-*.apk" -File | Sort-Object Name | Select-Object -Last 1
if (-not $apk) { throw "Bu klasörde nobet-*.apk yok." }
$ozet = "$($apk.FullName).sha256"
if (Test-Path $ozet) {
  $beklenen = ((Get-Content $ozet -Raw) -split '\s+')[0]
  if ((Get-FileHash $apk.FullName -Algorithm SHA256).Hash -ne $beklenen) { throw "APK bozuk: SHA-256 uyuşmuyor." }
}

$sonuc = (& $adb -s $Kutu install -r $apk.FullName 2>&1 | Out-String)
if ($sonuc -match "INSTALL_FAILED_UPDATE_INCOMPATIBLE|signatures do not match") {
  Write-Host "Kutudaki Nöbet farklı bir anahtarla imzalı. Önce kaldırılması gerekiyor;" -ForegroundColor Yellow
  Write-Host "kameralar ve ayarlar SİLİNİR (web sayfasından 'Yedek al' ile listeyi saklayabilirsiniz; şifreler yedeğe girmez)."
  if ((Read-Host "Kaldırılıp yeniden kurulsun mu? (E/H)") -notmatch '^[eEyY]') { throw "Kurulum iptal edildi." }
  & $adb -s $Kutu uninstall $Paket | Out-Host
  $sonuc = (& $adb -s $Kutu install $apk.FullName 2>&1 | Out-String)
}
if ($sonuc -notmatch "Success") { throw "Kurulum başarısız:`n$sonuc" }
Write-Host "Kuruldu: $($apk.Name)"

# Kutu açılınca ekranın kendiliğinden gelmesi ve web'den 'TV'de aç' için gerekli (Android 10).
[void](Kutuda "appops set $Paket SYSTEM_ALERT_WINDOW allow")
[void](Kutuda "am start -n $Paket/.tv.WallActivity")

$ip = ($Kutu -split ':')[0]
Write-Host "`nHazır. Tarayıcıda açın:  http://${ip}:8080" -ForegroundColor Green
