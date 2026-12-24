# Installs the app without questions, starts it with no Java on the PATH and checks that it works.
$ErrorActionPreference = "Stop"
$installer = Get-Item (Join-Path $PSScriptRoot "..\dist\VetClinic-1.0.0.exe")
$program = "$env:ProgramFiles\VetClinic\VetClinic.exe"
$database = "$env:USERPROFILE\.vetclinic\vetclinic.db"

$setup = Start-Process $installer "/quiet /norestart" -PassThru -Wait
if ($setup.ExitCode -ne 0) { throw "The installer returned $($setup.ExitCode)" }
if (-not (Test-Path $program)) { throw "The program was not installed" }

$shortcuts = Get-ChildItem "$env:PUBLIC\Desktop", "$env:ProgramData\Microsoft\Windows\Start Menu\Programs" `
    -Recurse -Filter "VetClinic.lnk"
if ($shortcuts.Count -lt 2) { throw "Desktop or Start menu shortcut is missing" }

$env:JAVA_HOME = ""
$env:PATH = "$env:SystemRoot\System32;$env:SystemRoot"
$app = Start-Process $program -PassThru
Start-Sleep -Seconds 15
if ($app.HasExited) { throw "The app closed by itself" }
if (-not (Test-Path $database)) { throw "The database was not created in the home folder" }

Add-Type -AssemblyName System.Windows.Forms, System.Drawing
$screen = [System.Windows.Forms.Screen]::PrimaryScreen.Bounds
$picture = New-Object System.Drawing.Bitmap $screen.Width, $screen.Height
[System.Drawing.Graphics]::FromImage($picture).CopyFromScreen(0, 0, 0, 0, $picture.Size)
$picture.Save((Join-Path $PSScriptRoot "..\dist\installed-app.png"))

Get-Process VetClinic | Stop-Process
Write-Output "Installed and started without Java. Shortcuts:"
$shortcuts.FullName
