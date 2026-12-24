<#
  Video katmanlarını donanımın mı (DEVICE) GPU'nun mu (CLIENT) birleştirdiğini ölçer.
  Kutuda yalnızca okuma yapar: dumpsys SurfaceFlinger.

  Çalıştırma:  powershell -ExecutionPolicy Bypass -File .\kompozisyon.ps1
#>
param([string]$Kutu = "192.168.30.116:5555")

$yerel = Get-ChildItem -Path (Join-Path $PSScriptRoot "araclar"), (Join-Path $PSScriptRoot "..\araclar") -Recurse -Filter "adb.exe" -File -ErrorAction SilentlyContinue | Select-Object -First 1
$adb = if ($yerel) { $yerel.FullName } else { "adb" }
& $adb connect $Kutu | Out-Host

$rapor = Join-Path $PSScriptRoot ("kompozisyon-{0:yyyyMMdd-HHmmss}.txt" -f (Get-Date))
$gorunumler = @(
  @{ Ad = "4'lü ızgara"; Anlatim = "Web arayüzünden 4'lü düzeni seçin" },
  @{ Ad = "Tek kamera tam ekran"; Anlatim = "Web arayüzünden tekli düzeni seçin" }
)
foreach ($g in $gorunumler) {
  Read-Host "`n$($g.Anlatim), görüntüler gelince 10 saniye bekleyip Enter'a basın" | Out-Null
  $dokum = & $adb -s $Kutu shell dumpsys SurfaceFlinger
  # HWC tablosu: biçim 842094169 (YV12) video katmanıdır; son sütun HWC_LAYER ise DEVICE, değilse ret nedeni.
  $satirlar = @(); $tabloda = $false
  foreach ($satir in $dokum) {
    if ($satir -match "h/w composer state") { $tabloda = $true; continue }
    if ($satir -match "^disp:") { $tabloda = $false }
    if ($tabloda -and $satir -match "\|\s*842094169\|.*\|\[([^\]]+)\]\|\[([^\]]+)\]\|.*\|\s*(\w+)\s*$") {
      $satirlar += [pscustomobject]@{ Kaynak = ($Matches[1] -replace "\s", ""); Hedef = ($Matches[2] -replace "\s", ""); Sonuc = $Matches[3] }
    }
  }
  $device = @($satirlar | Where-Object { $_.Sonuc -eq "HWC_LAYER" }).Count
  $ozet = "$($g.Ad): video katmanı $($satirlar.Count), DEVICE $device, CLIENT $($satirlar.Count - $device)"
  Write-Host $ozet -ForegroundColor Cyan
  $metin = @($satirlar | ForEach-Object { "  kaynak [$($_.Kaynak)] hedef [$($_.Hedef)] $($_.Sonuc)" })
  $metin | ForEach-Object { Write-Host $_ }
  Add-Content -Encoding UTF8 -Path $rapor -Value (@("== $ozet ==") + $metin + @("", "-- tam döküm --") + $dokum + @(""))
}
Write-Host "`nRapor: $rapor"
