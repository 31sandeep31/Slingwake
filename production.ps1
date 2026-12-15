param(
    [Parameter(Mandatory)][string]$AppId,
    [Parameter(Mandatory)][string]$RewardedId
)
$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot
if($AppId -cnotmatch '^ca-app-pub-[0-9]{16}~[0-9]{10}$' -or
   $RewardedId -cnotmatch '^ca-app-pub-[0-9]{16}/[0-9]{10}$' -or
   $AppId.Substring(0,27) -ne $RewardedId.Substring(0,27) -or
   $AppId.StartsWith('ca-app-pub-3940256099942544')){
    throw "Supply your own matching AdMob Android app ID and rewarded ad unit ID."
}
if(!(Test-Path private/upload.p12) -or !(Test-Path private/upload.properties)){throw "Upload signing files missing"}
"appId=$AppId`nrewardedId=$RewardedId" | Set-Content private/ads.properties -Encoding ascii
& ./gradlew.bat --max-workers=2 assembleRelease bundleRelease lintRelease
if($LASTEXITCODE){throw "Gradle build failed"}
python tools/package_release.py
if($LASTEXITCODE){throw "Packaging failed"}
& ./gradlew.bat --max-workers=2 validateBundle "-PbundleFile=release/Slingwake.aab"
if($LASTEXITCODE){throw "Bundle validation failed"}
& "$env:ANDROID_HOME\build-tools\36.0.0\apksigner.bat" verify release/Slingwake.apk
if($LASTEXITCODE){throw "APK verification failed"}
& "$env:JAVA_HOME\bin\jarsigner.exe" -verify release/Slingwake.aab
if($LASTEXITCODE){throw "Bundle signature verification failed"}
Copy-Item release/Slingwake.aab release/Slingwake-production.aab
Write-Output "Built release/Slingwake-production.aab. Verify consent, ad delivery and store declarations before publishing."
