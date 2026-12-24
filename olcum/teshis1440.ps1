<#
  1431p (temiz) ile 1440p (bozuk) birleştirilmiş ızgarayı aynı koşulda karşılaştırır.
  Kutuda yalnızca okur; ekran görüntüsünü /sdcard'a yazıp alır ve siler. Nöbet'in ızgara
  çözünürlüğü ayarını geçici olarak değiştirir, sonunda eski haline döndürür.
  Ekran görüntüsünde kamera görüntüleri bulunur.

  Çalıştırma:  powershell -ExecutionPolicy Bypass -File .\teshis1440.ps1
#>
param([string]$Kutu = "192.168.30.116")

$yerel = Get-ChildItem -Path (Join-Path $PSScriptRoot "araclar") -Recurse -Filter "adb.exe" -File -ErrorAction SilentlyContinue | Select-Object -First 1
$adb = if ($yerel) { $yerel.FullName } else { "adb" }
$seri = "${Kutu}:5555"
$web = "http://${Kutu}:8080"
& $adb connect $seri | Out-Host

$ayar = (Invoke-RestMethod "$web/api/config").settings
if (-not $ayar.composite) { throw "Önce Ayarlar'dan 'Izgarayı birleştir' açık olmalı." }
function Ayarla([int]$genislik) {
  $yeni = $ayar.PSObject.Copy(); $yeni.compositeWidth = $genislik
  Invoke-RestMethod "$web/api/settings" -Method Put -Headers @{ "X-Nobet" = "1" } -ContentType "application/json" -Body ($yeni | ConvertTo-Json) | Out-Null
}

$klasor = Join-Path $PSScriptRoot ("teshis-{0:yyyyMMdd-HHmmss}" -f (Get-Date))
New-Item -ItemType Directory -Path $klasor | Out-Null
try {
  Read-Host "TV'de 4'lü ızgara açık olsun, sonra Enter'a basın" | Out-Null
  foreach ($genislik in 2544, 2560) {
    Write-Host "`n$genislik genişliği deneniyor, 20 saniye bekleniyor..." -ForegroundColor Cyan
    Ayarla $genislik
    Start-Sleep -Seconds 20
    $on = Join-Path $klasor "$genislik"
    & $adb -s $seri shell "su 0 cat /sys/class/disp/disp/attr/sys" | Set-Content -Encoding UTF8 "$on-ekran-donanimi.txt"
    & $adb -s $seri shell "dumpsys SurfaceFlinger" | Set-Content -Encoding UTF8 "$on-surfaceflinger.txt"
    & $adb -s $seri shell "su 0 dmesg | grep -iE 'disp|iommu|de_|underflow|afbc|g2d|mali' | tail -60" | Set-Content -Encoding UTF8 "$on-cekirdek.txt"
    & $adb -s $seri shell "screencap -p /sdcard/nobet-teshis.png" | Out-Null
    & $adb -s $seri pull /sdcard/nobet-teshis.png "$on-ekran-goruntusu.png" | Out-Null
    & $adb -s $seri shell "rm /sdcard/nobet-teshis.png" | Out-Null
    Read-Host "TV'nin telefonla fotoğrafını çekin (bozuk mu temiz mi), sonra Enter" | Out-Null
  }
} finally {
  Ayarla ([int]$ayar.compositeWidth)
  Write-Host "Ayar eski haline döndürüldü ($($ayar.compositeWidth))."
}
Compress-Archive -Path "$klasor\*" -DestinationPath "$klasor.zip" -Force
Write-Host "`nGönderilecek dosya: $klasor.zip" -ForegroundColor Green
