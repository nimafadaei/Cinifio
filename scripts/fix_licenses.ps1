$licDir = "C:\Users\asus\AppData\Local\Android\Sdk\licenses"
if (-not (Test-Path $licDir)) {
    New-Item -ItemType Directory -Force -Path $licDir | Out-Null
}

$hashes = @(
    "24333f8a63cbd8224e723e4f7fb99c717e43c458",
    "d56f5187479451eabf01fb78af6dfcb131a6481e",
    "89386a27e86804d411e542883ed56a78d8ff3773",
    "84831b9409646a918e30573bab4c9c91346d8abd",
    "601085b2e2f797743b66d535b46d0c3597b5c1f1",
    "85fc6f090d8037b5a1a6341981a7f340200d4445"
)
[System.IO.File]::WriteAllText("$licDir\android-sdk-license", ($hashes -join "`n") + "`n")

$previewHashes = @(
    "84831b9409646a918e30573bab4c9c91346d8abd",
    "7993a44a35e40c15b5f90eee0abe45c6db80e1f6",
    "a5b79366a38ddde674f7e147d294263ae288ec59"
)
[System.IO.File]::WriteAllText("$licDir\android-sdk-preview-license", ($previewHashes -join "`n") + "`n")

Write-Host "Licenses written with Unix newlines successfully."
