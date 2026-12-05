<#
.SYNOPSIS
    Build debug APK, dengan opsi install ke HP atau emulator melalui ADB.
.DESCRIPTION
    Tanpa parameter, hanya membuat APK dan tidak membutuhkan perangkat atau ADB.
    Gunakan -Install untuk perangkat yang sudah terhubung, -Connect untuk Wi-Fi,
    atau -MuMu untuk menghubungkan port lokal MuMuPlayer.
    Pairing Wireless Debugging pertama kali menggunakan -Pair bersama -Connect.
    Kode pairing dimasukkan langsung pada prompt ADB, bukan disimpan di script.
#>

[CmdletBinding()]
param(
    [switch]$Clean,
    [switch]$Install,
    [string]$Device,
    [string]$Connect,
    [string]$Pair,
    [switch]$MuMu,
    [switch]$SkipLaunch,
    [switch]$Help
)

# Status daemon ADB ditulis ke stderr. Periksa exit code setiap proses secara eksplisit.
$ErrorActionPreference = "Continue"
Set-Location -LiteralPath $PSScriptRoot -ErrorAction Stop

if ($Help) {
    Write-Host @"
Pemakaian dari PowerShell atau terminal di folder proyek:
  .\build-debug.bat                         Build APK saja (tanpa perangkat)
  .\build-debug.bat -Clean                  Clean lalu build APK
  .\build-debug.bat -Install                Build, install, dan buka aplikasi
  .\build-debug.bat -Device SERIAL          Install ke perangkat tertentu
  .\build-debug.bat -Connect IP:PORT        Hubungkan Wi-Fi, build, lalu install
  .\build-debug.bat -Pair IP:PAIR_PORT -Connect IP:CONNECT_PORT
                                           Pairing pertama kali, lalu install
  .\build-debug.bat -MuMu                   Build dan install ke MuMuPlayer
  Tambahkan -SkipLaunch untuk install tanpa membuka aplikasi.

Wireless Debugging tanpa kabel membutuhkan HP Android 11+ dan Wi-Fi yang sama.
Port pairing berasal dari dialog 'Pair using pairing code'. Port koneksi berasal
dari halaman utama 'Wireless debugging'. Kedua port tersebut berbeda.
"@
    exit 0
}

if ($Pair -and -not $Connect) {
    Write-Host "[ERROR] Gunakan -Pair IP:PAIR_PORT bersama -Connect IP:CONNECT_PORT." -ForegroundColor Red
    exit 1
}

if ($MuMu -and ($Pair -or $Connect)) {
    Write-Host "[ERROR] Pilih -MuMu atau koneksi Wi-Fi melalui -Pair/-Connect." -ForegroundColor Red
    exit 1
}

$gradlew = Join-Path $PSScriptRoot "gradlew.bat"
if (-not (Test-Path -LiteralPath $gradlew -PathType Leaf)) {
    Write-Host "[ERROR] gradlew.bat tidak ditemukan di $PSScriptRoot!" -ForegroundColor Red
    exit 1
}

$shouldInstall = $Install -or $Device -or $Connect -or $MuMu
$targetDevice = $null

if ($shouldInstall) {
    # Utamakan Platform-tools SDK karena ADB bawaan emulator bisa terlalu lama untuk pairing.
    $sdkRoots = @($env:ANDROID_HOME, $env:ANDROID_SDK_ROOT)
    if ($env:LOCALAPPDATA) {
        $sdkRoots += Join-Path $env:LOCALAPPDATA "Android\Sdk"
    }
    $localProperties = Join-Path $PSScriptRoot "local.properties"
    if (Test-Path -LiteralPath $localProperties) {
        foreach ($line in (Get-Content -LiteralPath $localProperties)) {
            if ($line -match '^\s*sdk\.dir\s*=\s*(.+)$') {
                $sdkRoots = @($matches[1].Trim().Replace('\:', ':').Replace('\\', '\')) + $sdkRoots
                break
            }
        }
    }

    $adbCandidates = @($sdkRoots | Where-Object { $_ } | ForEach-Object {
        Join-Path $_ "platform-tools\adb.exe"
    })
    $adbCommand = Get-Command adb.exe -CommandType Application -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($adbCommand) {
        $adbCandidates += $adbCommand.Source
    }
    if ($MuMu) {
        $adbCandidates += @(
            "D:\MuMuPlayerGlobal\nx_device\15.0\shell\adb.exe",
            "D:\MuMuPlayerGlobal\nx_main\adb.exe"
        )
    }
    $adb = $adbCandidates | Where-Object { Test-Path -LiteralPath $_ -PathType Leaf } | Select-Object -First 1

    if (-not $adb) {
        Write-Host "[ERROR] adb.exe tidak ditemukan. Pasang Android SDK Platform-tools melalui SDK Manager." -ForegroundColor Red
        Write-Host "Untuk build APK saja, jalankan .\build-debug.bat tanpa opsi install." -ForegroundColor Yellow
        exit 1
    }
    Write-Host "[ADB] Menggunakan $adb" -ForegroundColor Cyan

    if ($Pair) {
        Write-Host "[ADB] Pairing ke $Pair. Masukkan kode dari HP saat diminta ADB." -ForegroundColor Green
        & $adb pair $Pair
        if ($LASTEXITCODE -ne 0) {
            Write-Host "[ERROR] Pairing gagal. Periksa port pairing dan kode pada dialog HP." -ForegroundColor Red
            exit 1
        }
    }

    if ($Connect) {
        Write-Host "[ADB] Menghubungkan ke $Connect..." -ForegroundColor Green
        & $adb connect $Connect
        if ($LASTEXITCODE -ne 0) {
            Write-Host "[ERROR] Koneksi gagal. Gunakan port dari halaman utama Wireless debugging." -ForegroundColor Red
            exit 1
        }
    }

    if ($MuMu) {
        & $adb connect 127.0.0.1:16384 *> $null
        & $adb connect 127.0.0.1:7555 *> $null
    }

    $devicesRaw = @(& $adb devices)
    if ($LASTEXITCODE -ne 0) {
        Write-Host "[ERROR] Gagal membaca daftar perangkat ADB." -ForegroundColor Red
        exit 1
    }
    $activeDevices = @(foreach ($line in $devicesRaw) {
        if ($line -match '^(\S+)\s+device\s*$') {
            $matches[1]
        }
    })

    if ($Device) {
        $targetDevice = $Device
    } elseif ($Connect) {
        $targetDevice = $Connect
    } else {
        $candidates = $activeDevices
        if ($MuMu) {
            $candidates = @($activeDevices | Where-Object { $_ -in @("127.0.0.1:16384", "127.0.0.1:7555") })
        }
        if ($candidates.Count -gt 1) {
            Write-Host "[ERROR] Ada beberapa perangkat. Pilih target dengan -Device SERIAL:" -ForegroundColor Red
            $candidates | ForEach-Object { Write-Host "  $_" }
            exit 1
        }
        if ($candidates.Count -eq 1) {
            $targetDevice = $candidates[0]
        }
    }

    if (-not $targetDevice -or $targetDevice -notin $activeDevices) {
        Write-Host "[ERROR] Perangkat target belum tersambung atau belum berstatus 'device'." -ForegroundColor Red
        Write-Host ($devicesRaw -join "`n")
        Write-Host "Aktifkan Wireless debugging dan gunakan -Connect IP:PORT, atau buka MuMuPlayer untuk -MuMu." -ForegroundColor Yellow
        Write-Host "Pastikan HP dan laptop ada di Wi-Fi yang sama; lakukan -Pair pada koneksi pertama." -ForegroundColor Yellow
        exit 1
    }
    Write-Host "[ADB] Target install: $targetDevice" -ForegroundColor Cyan
}

Write-Host "[BUILD] Mengompilasi Debug APK via Gradle..." -ForegroundColor Green
$gradleArgs = @(':app:assembleDebug', '--console=plain')
if ($Clean) {
    $gradleArgs = @('clean') + $gradleArgs
}
& $gradlew @gradleArgs
$buildStatus = $LASTEXITCODE
if ($buildStatus -ne 0) {
    Write-Host "[ERROR] Kompilasi Gradle gagal dengan exit code $buildStatus!" -ForegroundColor Red
    exit $buildStatus
}

$apkPath = Join-Path $PSScriptRoot "app\build\outputs\apk\debug\app-debug.apk"
if (-not (Test-Path -LiteralPath $apkPath -PathType Leaf)) {
    Write-Host "[ERROR] File APK tidak ditemukan di $apkPath!" -ForegroundColor Red
    exit 1
}

$apkInfo = Get-Item -LiteralPath $apkPath
$apkSizeMB = [math]::Round($apkInfo.Length / 1MB, 2)
Write-Host "[OK] APK debug berhasil dibuat ($apkSizeMB MB): $apkPath" -ForegroundColor Cyan

if (-not $shouldInstall) {
    exit 0
}

Write-Host "[INSTALL] Menginstall APK ke $targetDevice..." -ForegroundColor Green
$installOutput = @(& $adb -s $targetDevice install -r $apkPath 2>&1)
$installStatus = $LASTEXITCODE
Write-Host ($installOutput -join "`n")

if ($installStatus -ne 0 -or -not ($installOutput -match '^\s*Success\s*$')) {
    Write-Host "[ERROR] Gagal menginstall APK ke $targetDevice!" -ForegroundColor Red
    exit 1
}

if (-not $SkipLaunch) {
    Write-Host "[LAUNCH] Membuka aplikasi di $targetDevice..." -ForegroundColor Green
    $launchOutput = @(& $adb -s $targetDevice shell am start -W -n "com.gdgocwidyatama.sukiwalls/.MainActivity" 2>&1)
    $launchStatus = $LASTEXITCODE
    Write-Host ($launchOutput -join "`n")
    if ($launchStatus -ne 0 -or ($launchOutput -match '^\s*(Error|Exception)')) {
        Write-Host "[ERROR] APK terinstall, tetapi aplikasi gagal dibuka." -ForegroundColor Red
        exit 1
    }
}

Write-Host "[OK] Selesai. APK terinstall di $targetDevice." -ForegroundColor Green
exit 0
