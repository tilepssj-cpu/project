# Builds the Windows installer into the dist folder.
# Needs JDK 25 (JAVA_HOME) and WiX Toolset 3.14.
$ErrorActionPreference = "Stop"
Set-Location (Join-Path $PSScriptRoot "..")

if ($env:WIX) { $env:PATH = (Join-Path $env:WIX "bin") + ";" + $env:PATH }

.\mvnw.cmd -B clean package
if ($LASTEXITCODE -ne 0) { throw "The build or the tests failed" }

& "$env:JAVA_HOME\bin\jpackage.exe" `
    --type exe `
    --name VetClinic `
    --app-version 1.0.0 `
    --vendor "Zhanyshbekov Tillebaldy" `
    --description "Vet Clinic records" `
    --input target\app `
    --main-jar vet-clinic-1.0.0.jar `
    --main-class kg.ecla.vetclinic.Launcher `
    --java-options "--enable-native-access=ALL-UNNAMED" `
    --icon packaging\app.ico `
    --dest dist `
    --win-shortcut --win-menu --win-dir-chooser `
    --win-menu-group "Vet Clinic" `
    --win-upgrade-uuid 6f0d1c52-3b0e-4f7a-9a51-2c7d8e4b9f10
if ($LASTEXITCODE -ne 0) { throw "jpackage failed" }

Get-ChildItem dist
