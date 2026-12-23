<#
  Kurulu uygulamayı saatlerce izler: bellek, sıcaklık, yayın durumu, yeniden bağlanma ve çökme.
  Kutuda yalnızca okuma yapar.

    powershell -ExecutionPolicy Bypass -File .\uzun_test.ps1 -Saat 8
#>
param(
  [string]$Kutu = "192.168.30.116:5555",
  [double]$Saat = 8,
  [int]$AralikSn = 60,
  [int]$Port = 8080
)
$ErrorActionPreference = "Continue"
$Paket = "tr.nobet.tv"
$adbYerel = Get-ChildItem -Path $PSScriptRoot, (Join-Path $PSScriptRoot "..") -Recurse -Filter "adb.exe" -File -ErrorAction SilentlyContinue | Select-Object -First 1
$adb = if ($adbYerel) { $adbYerel.FullName } else { "adb" }
function Kutuda([string]$komut) { (& $adb -s $Kutu shell $komut 2>&1 | Out-String) }

& $adb connect $Kutu | Out-Host
$ip = ($Kutu -split ':')[0]
$dosya = Join-Path $PSScriptRoot ("uzun-" + (Get-Date -Format "yyyyMMdd-HHmm") + ".csv")
"zaman,surec,bellek_kb,en_sicak_c,oynayan,toplam,yeniden_baglanma,dusen_kare" | Set-Content -Path $dosya -Encoding UTF8
[void](& $adb -s $Kutu logcat -b crash -c 2>&1)

$bitis = (Get-Date).AddHours($Saat)
$ornekler = @()
while ((Get-Date) -lt $bitis) {
  $surec = (Kutuda "pidof $Paket").Trim()
  $bellek = 0
  if ((Kutuda "dumpsys meminfo $Paket") -match 'TOTAL\s+(\d+)') { $bellek = [int]$Matches[1] }
  $isilar = @([regex]::Matches((Kutuda "cat /sys/class/thermal/thermal_zone*/temp"), '(?m)^\s*(\d{4,6})\s*$') | ForEach-Object { [int]$_.Groups[1].Value / 1000 })
  $isi = if ($isilar.Count) { ($isilar | Measure-Object -Maximum).Maximum } else { "" }
  $oynayan = ""; $toplam = ""; $yeniden = ""; $dusen = ""
  try {
    $d = Invoke-RestMethod -Uri "http://${ip}:$Port/api/status" -TimeoutSec 15
    $k = @($d.cameras.PSObject.Properties | ForEach-Object { $_.Value })
    $toplam = $k.Count
    $oynayan = @($k | Where-Object { $_.state -eq "PLAYING" }).Count
    $yeniden = ($k | Measure-Object -Property reconnects -Sum).Sum
    $dusen = ($k | Measure-Object -Property dropped -Sum).Sum
  } catch {}
  $satir = "$(Get-Date -Format s),$surec,$bellek,$isi,$oynayan,$toplam,$yeniden,$dusen"
  Add-Content -Path $dosya -Value $satir
  Write-Host $satir
  $ornekler += [pscustomobject]@{ Surec = $surec; Bellek = $bellek; Isi = $isi }
  Start-Sleep -Seconds $AralikSn
}

$cokme = (& $adb -s $Kutu logcat -b crash -d 2>&1 | Out-String)
$dolu = @($ornekler | Where-Object { $_.Bellek -gt 0 })
$ozet = @("Örnek: $($ornekler.Count)")
$ozet += "Farklı süreç kimliği (1 olmalı): $(@($ornekler.Surec | Sort-Object -Unique).Count)"
$ozet += "Çökme günlüğünde $Paket : $(if ($cokme -match [regex]::Escape($Paket)) { 'VAR' } else { 'yok' })"
if ($dolu.Count -ge 4) {
  # İlk örnekler açılışı içerdiğinden atlanır.
  $n = [math]::Max(1, [int]($dolu.Count / 4))
  $bas = ($dolu | Select-Object -Skip 1 -First $n | Measure-Object Bellek -Average).Average
  $son = ($dolu | Select-Object -Last $n | Measure-Object Bellek -Average).Average
  $ozet += "Bellek (ilk -> son çeyrek, MB): $([int]($bas/1024)) -> $([int]($son/1024))"
}
$isilar = @($ornekler | Where-Object { $_.Isi -ne "" } | ForEach-Object { $_.Isi })
if ($isilar.Count) { $ozet += "En yüksek sıcaklık: $(($isilar | Measure-Object -Maximum).Maximum) C" }
$ozet | ForEach-Object { Write-Host $_ }
Add-Content -Path $dosya -Value ($ozet | ForEach-Object { "# $_" })
Write-Host "Kayıt: $dosya"
