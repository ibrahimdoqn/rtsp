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
  $satirlar = @($dokum | Select-String -SimpleMatch "fmt[72]")
  $device = @($satirlar | Where-Object { $_.Line -match "DEVICE" }).Count
  $client = @($satirlar | Where-Object { $_.Line -match "CLIENT" }).Count
  $ozet = "$($g.Ad): fmt[72] satırı $($satirlar.Count), DEVICE $device, CLIENT $client"
  Write-Host $ozet -ForegroundColor Cyan
  $satirlar | ForEach-Object { Write-Host "  $($_.Line.Trim())" }
  Add-Content -Encoding UTF8 -Path $rapor -Value (@("== $ozet ==") + @($satirlar | ForEach-Object { $_.Line }) + @("", "-- tam döküm --") + $dokum + @(""))
}
Write-Host "`nRapor: $rapor"
