$sdkDir = 'C:\Users\asus\AppData\Local\Android\Sdk'
$env:JAVA_HOME = 'C:\Program Files\Microsoft\jdk-17.0.20.101-hotspot'
$env:ANDROID_HOME = $sdkDir
$env:ANDROID_SDK_ROOT = $sdkDir
$env:Path = "$($env:JAVA_HOME)\bin;$sdkDir\cmdline-tools\latest\bin;$($env:Path)"

Write-Host "Accepting all Android SDK licenses..."
$sdkmanager = "$sdkDir\cmdline-tools\latest\bin\sdkmanager.bat"

# Pipe yes to accept all licenses
& cmd.exe /c "echo y| echo y| echo y| echo y| echo y| echo y| echo y| `"$sdkmanager`" --licenses --sdk_root=`"$sdkDir`""

Write-Host "Installing platforms and build-tools..."
& cmd.exe /c "echo y| `"$sdkmanager`" `"platforms;android-34`" `"platforms;android-35`" `"platforms;android-36`" `"build-tools;35.0.0`" --sdk_root=`"$sdkDir`""

Write-Host "Done SDK setup!"
