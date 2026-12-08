<#
    Build a signed release APK for Week Recipe and copy it to Week_Recipe\dist\.

    Prerequisites (once):
      1. keytool -genkeypair -v -keystore week-recipe-release.jks -alias week-recipe -keyalg RSA -keysize 2048 -validity 10000
      2. fill week-recipe-release.jks + passwords into keystore.properties

    Usage:  powershell -ExecutionPolicy Bypass -File .\build-release.ps1
            .\build-release.ps1 -JdkHome "C:\Program Files\Java\jdk-11.0.13"
#>
param(
    [string]$JdkHome = "C:\Program Files\Java\jdk-11.0.13"
)

$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

# AGP 7.2.2 / Gradle 7.3.3 do not run on JDK 17+; pin the build to JDK 11.
if (-not (Test-Path (Join-Path $JdkHome "bin\java.exe"))) {
    throw "JDK 11 not found at '$JdkHome'. Pass the right folder with -JdkHome."
}
$env:JAVA_HOME = $JdkHome
$env:PATH = (Join-Path $JdkHome "bin") + ";" + $env:PATH

if (-not (Test-Path "keystore.properties")) {
    throw "keystore.properties is missing - copy your signing passwords into it first."
}
if (-not (Test-Path "week-recipe-release.jks")) {
    Write-Warning "week-recipe-release.jks not found: the APK will be UNSIGNED and Android will refuse to install it."
}

& ".\gradlew.bat" clean assembleRelease --console=plain
if ($LASTEXITCODE -ne 0) { throw "Gradle failed with exit code $LASTEXITCODE" }

$releaseDir = "app\build\outputs\apk\release"
$apk = Join-Path $releaseDir "app-release.apk"
if (-not (Test-Path $apk)) {
    $apk = Join-Path $releaseDir "app-release-unsigned.apk"
    Write-Warning "Only the unsigned APK was produced - fix keystore.properties to get an installable build."
}
if (-not (Test-Path $apk)) { throw "No APK found under $releaseDir" }

$version = (Select-String -Path "app\build.gradle" -Pattern 'versionName\s+"([^"]+)"').Matches[0].Groups[1].Value
$dist = Join-Path $PSScriptRoot "dist"
New-Item -ItemType Directory -Force -Path $dist | Out-Null
$target = Join-Path $dist ("WeekRecipe-" + $version + ".apk")
Copy-Item $apk $target -Force

Write-Host ""
Write-Host "APK ready: $target" -ForegroundColor Green
Write-Host "Upload that file to a GitHub Release."
