$ErrorActionPreference = 'Stop'
$sdkDir = 'C:\Users\asus\AppData\Local\Android\Sdk'
$cmdlineZip = "$sdkDir\cmdline-tools.zip"
$tempExtract = "$sdkDir\cmdline-temp"
$targetLatest = "$sdkDir\cmdline-tools\latest"

Write-Host "Downloading Android Command-line Tools (153MB)..."
$url = 'https://dl.google.com/android/repository/commandlinetools-win-11076708_latest.zip'
curl.exe -L -o $cmdlineZip $url

Write-Host "Extracting Command-line Tools..."
if (Test-Path $tempExtract) { Remove-Item -Recurse -Force $tempExtract }
Expand-Archive -Path $cmdlineZip -DestinationPath $tempExtract -Force

if (-not (Test-Path "$sdkDir\cmdline-tools")) {
    New-Item -ItemType Directory -Force -Path "$sdkDir\cmdline-tools" | Out-Null
}
if (Test-Path $targetLatest) { Remove-Item -Recurse -Force $targetLatest }

Move-Item -Path "$tempExtract\cmdline-tools" -Destination $targetLatest -Force
Remove-Item -Force $cmdlineZip
Remove-Item -Recurse -Force $tempExtract

Write-Host "Android Command-line Tools installed successfully at $targetLatest"
