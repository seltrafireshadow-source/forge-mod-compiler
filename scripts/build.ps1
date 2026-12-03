# ============================================================================
#  Build mod lewat komputer sendiri (Windows).
#
#  Pakai (klik dua kali build.bat, atau lewat Command Prompt):
#      build.bat             -> build ketiga versi
#      build.bat 1.12.2      -> build satu versi saja
#
#  Syarat: JDK 8 dan Python 3.
#  Kalau tidak punya JDK 8, pakai GitHub Actions (lihat README) — tidak perlu
#  install apa pun di komputer.
# ============================================================================
$ErrorActionPreference = "Stop"

$Root = Split-Path -Parent $PSScriptRoot
Set-Location $Root

$Versi = if ($args.Count -ge 1 -and $args[0]) { $args[0] } else { "semua" }
$SemuaVersi = @("1.7.10", "1.12.2", "1.16.5", "semua")

if ($Versi -eq "-h" -or $Versi -eq "--help" -or $Versi -eq "help") {
    Write-Host "Pakai: build.bat [semua|1.7.10|1.12.2|1.16.5]"
    exit 0
}
if ($SemuaVersi -notcontains $Versi) {
    Write-Host "Versi tidak dikenal: $Versi"
    Write-Host "Pilihan: semua | 1.7.10 | 1.12.2 | 1.16.5"
    exit 1
}

$JavaBin = $null
if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME "bin\java.exe"))) {
    $JavaBin = Join-Path $env:JAVA_HOME "bin\java.exe"
} else {
    $cmd = Get-Command java -ErrorAction SilentlyContinue
    if ($cmd) { $JavaBin = $cmd.Source }
}
if (-not $JavaBin) {
    Write-Host "ERROR: Java tidak ditemukan. Install JDK 8 dulu."
    Write-Host "  https://adoptium.net/temurin/releases/?version=8"
    exit 1
}

$JavaVer = (& $JavaBin -version 2>&1 | Select-Object -First 1) -replace '.*"([^"]+)".*', '$1'
if ($JavaVer -notlike "1.8.*") {
    Write-Host "ERROR: Java yang aktif versi $JavaVer, bukan 8."
    Write-Host "Toolchain Forge di repo ini butuh JDK 8."
    Write-Host "Set JAVA_HOME ke folder JDK 8, contoh:"
    Write-Host '  setx JAVA_HOME "C:\Program Files\Eclipse Adoptium\jdk-8..."'
    Write-Host "Atau pakai tombol Run workflow di GitHub (lihat README)."
    exit 1
}

$Python = $null
foreach ($cand in @("py", "python", "python3")) {
    $c = Get-Command $cand -ErrorAction SilentlyContinue
    if ($c) { $Python = $c.Source; break }
}
if (-not $Python) {
    Write-Host "ERROR: Python 3 tidak ditemukan. Install dari https://www.python.org/downloads/"
    exit 1
}
if ($Python -like "*\py.exe") {
    $PythonArgs = @("-3")
} else {
    $PythonArgs = @()
}

$BuildList = if ($Versi -eq "semua") { @("1.7.10", "1.12.2", "1.16.5") } else { @($Versi) }
New-Item -ItemType Directory -Force -Path (Join-Path $Root "dist") | Out-Null

foreach ($v in $BuildList) {
    Write-Host ""
    Write-Host "============================================================"
    Write-Host "  BUILD MINECRAFT $v"
    Write-Host "============================================================"

    & $Python @PythonArgs (Join-Path $Root "scripts\siapkan-mod.py") $v
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

    Push-Location (Join-Path $Root $v)
    try {
        if (-not (Test-Path ".\gradlew.bat")) { throw "gradlew.bat tidak ada di $v" }
        & ".\gradlew.bat" --no-daemon --stacktrace build
        if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    } finally {
        Pop-Location
    }

    $libs = Join-Path $Root "$v\build\libs"
    $jar = Get-ChildItem $libs -Filter *.jar -File |
        Where-Object { $_.Name -notlike "*-sources.jar" -and $_.Name -notlike "*-deobf.jar" } |
        Select-Object -First 1
    if (-not $jar) {
        Write-Host "ERROR: jar hasil build tidak ditemukan untuk $v."
        exit 1
    }
    Copy-Item $jar.FullName (Join-Path $Root "dist\mod-$v.jar") -Force
    Write-Host "  -> $(Join-Path $Root "dist\mod-$v.jar")"
}

Write-Host ""
Write-Host "SELESAI. Jar ada di folder: $(Join-Path $Root 'dist')"
Get-ChildItem (Join-Path $Root "dist") -Filter *.jar | ForEach-Object { Write-Host "  $($_.Name)" }