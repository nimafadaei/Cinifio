@echo off
set LIC_DIR=C:\Users\asus\AppData\Local\Android\Sdk\licenses
if not exist "%LIC_DIR%" mkdir "%LIC_DIR%"

(
echo 24333f8a63cbd8224e723e4f7fb99c717e43c458
echo d56f5187479451eabf01fb78af6dfcb131a6481e
echo 89386a27e86804d411e542883ed56a78d8ff3773
echo 84831b9409646a918e30573bab4c9c91346d8abd
echo 601085b2e2f797743b66d535b46d0c3597b5c1f
echo 85fc6f090d8037b5a1a6341981a7f340200d4445
) > "%LIC_DIR%\android-sdk-license"

(
echo 84831b9409646a918e30573bab4c9c91346d8abd
echo 7993a44a35e40c15b5f90eee0abe45c6db80e1f6
echo a5b79366a38ddde674f7e147d294263ae288ec59
) > "%LIC_DIR%\android-sdk-preview-license"

(
echo d976f686e30d140b642233492c6add8c8660579a
) > "%LIC_DIR%\android-sdk-arm-dbt-license"

echo Done writing licenses.
