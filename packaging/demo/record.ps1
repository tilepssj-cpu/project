# Records the screencast on a clean Windows machine (GitHub Actions).
# The app is installed from the real .exe. DemoDriver then moves the mouse inside the app,
# and this script does everything outside of it: the installer, file dialogs and database viewer.
$ErrorActionPreference = "Stop"
$root = Resolve-Path (Join-Path $PSScriptRoot "..\..")
$out = Join-Path $root "demo-out"
$program = "$env:ProgramFiles\VetClinic"
$database = "$env:USERPROFILE\.vetclinic\vetclinic.db"
$copy = "$env:USERPROFILE\Documents\clinic.vetbackup"
New-Item -ItemType Directory -Force $out | Out-Null
$shell = New-Object -ComObject WScript.Shell

Add-Type @"
using System;
using System.Runtime.InteropServices;
public static class Native {
    [StructLayout(LayoutKind.Sequential, CharSet = CharSet.Ansi)]
    public struct DEVMODE {
        [MarshalAs(UnmanagedType.ByValTStr, SizeConst = 32)] public string dmDeviceName;
        public short dmSpecVersion, dmDriverVersion, dmSize, dmDriverExtra;
        public int dmFields, dmPositionX, dmPositionY, dmDisplayOrientation, dmDisplayFixedOutput;
        public short dmColor, dmDuplex, dmYResolution, dmTTOption, dmCollate;
        [MarshalAs(UnmanagedType.ByValTStr, SizeConst = 32)] public string dmFormName;
        public short dmLogPixels;
        public int dmBitsPerPel, dmPelsWidth, dmPelsHeight, dmDisplayFlags, dmDisplayFrequency;
        public int a, b, c, d, e, f, g, h;
    }
    [DllImport("user32.dll")] static extern int EnumDisplaySettings(string n, int m, ref DEVMODE d);
    [DllImport("user32.dll")] static extern int ChangeDisplaySettings(ref DEVMODE d, int f);
    [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
    [DllImport("user32.dll")] static extern bool SetCursorPos(int x, int y);
    [DllImport("user32.dll")] static extern void mouse_event(int f, int x, int y, int d, int e);
    [DllImport("user32.dll")] static extern void keybd_event(byte k, byte s, int f, int e);
    public static int Resize(int w, int h) {
        DEVMODE d = new DEVMODE(); d.dmSize = (short) Marshal.SizeOf(typeof(DEVMODE));
        EnumDisplaySettings(null, -1, ref d);
        d.dmPelsWidth = w; d.dmPelsHeight = h; d.dmFields = 0x180000;
        return ChangeDisplaySettings(ref d, 0);
    }
    public static void Move(int x, int y) { SetCursorPos(x, y); }
    public static void Win(char k) {
        keybd_event(0x5B, 0, 0, 0); keybd_event((byte) k, 0, 0, 0);
        keybd_event((byte) k, 0, 2, 0); keybd_event(0x5B, 0, 2, 0);
    }
}
"@

function Mark($step) {
    $time = [DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds()
    [IO.File]::AppendAllText("$out\marks.txt", "$step;$time`n")
}
function Keys($text, $wait) { $shell.SendKeys($text); Start-Sleep -Milliseconds $wait }
# SendKeys gives + ^ % ~ ( ) a special meaning, so a path goes through the clipboard.
function Paste($text) { Set-Clipboard $text; Start-Sleep -Milliseconds 400; Keys "^v" 1200 }

[Native]::SetProcessDPIAware() | Out-Null
Write-Output "Resolution change: $([Native]::Resize(1920, 1080))"
Start-Sleep 2
[Native]::Win('D')
Start-Sleep 1
Remove-Item "$env:PUBLIC\Desktop\*.lnk", "$env:USERPROFILE\Desktop\*" -Force -ErrorAction SilentlyContinue
[Native]::Move(1500, 700)

$start = New-Object System.Diagnostics.ProcessStartInfo "ffmpeg", `
    "-y -f gdigrab -framerate 25 -i desktop -c:v libx264 -preset ultrafast -crf 16 -pix_fmt yuv420p `"$out\screen.mkv`""
# The log keeps the exact start time of the recording, which the editing needs.
Set-Location $out
$start.EnvironmentVariables["FFREPORT"] = "file=ffmpeg.log:level=32"
$start.WorkingDirectory = $out
$start.RedirectStandardInput = $true
$start.UseShellExecute = $false
$ffmpeg = [System.Diagnostics.Process]::Start($start)
Start-Sleep 4
try {
    Copy-Item "$root\dist\VetClinic-1.0.0.exe" "$env:USERPROFILE\Desktop"
    Start-Sleep 2
    Mark "2.1"
    Start-Sleep 2
    $setup = Start-Process "$env:USERPROFILE\Desktop\VetClinic-1.0.0.exe" -PassThru
    for ($i = 0; $i -lt 60 -and -not $shell.AppActivate("VetClinic Setup"); $i++) { Start-Sleep 1 }
    Start-Sleep 3
    Keys "{ENTER}" 4000
    Mark "2.2"
    Start-Sleep 2
    Keys "{ENTER}" 3000
    Keys "{ENTER}" 1000
    for ($i = 0; $i -lt 90 -and -not (Test-Path "$program\VetClinic.exe"); $i++) { Start-Sleep 1 }
    Start-Sleep 6
    $shell.AppActivate("VetClinic Setup") | Out-Null
    Keys "{ENTER}" 2500
    Mark "2.3"
    Start-Sleep 3
    # The Start menu search is empty on a new machine, so its folder is shown instead.
    explorer "$env:ProgramData\Microsoft\Windows\Start Menu\Programs\Vet Clinic"
    Start-Sleep 6
    Mark "cut"
    [Native]::Win('D')
    Start-Sleep 1
    if (-not (Test-Path "$program\VetClinic.exe")) { throw "The app is not installed" }

    # The installed app starts with the demo driver on top. The program itself is not changed.
    Copy-Item "$root\target\test-classes" "$program\app\demo" -Recurse
    $config = "$program\app\VetClinic.cfg"
    (Get-Content $config) `
        -replace "app\.mainclass=.*", "app.mainclass=kg.ecla.vetclinic.DemoDriver" `
        -replace "\[JavaOptions\]", "[JavaOptions]`njava-options=-Dglass.win.uiScale=1.5`njava-options=-Ddemo.folder=$out" `
        -replace "^\[Application\]", "[Application]`napp.classpath=`$APPDIR\demo" | Set-Content $config
    Get-Content $config
    $app = Start-Process "$program\VetClinic.exe" -PassThru

    $deadline = (Get-Date).AddMinutes(12)
    while (-not $app.HasExited -and (Get-Date) -lt $deadline) {
        if (Test-Path "$out\viewer.request") {
            $viewer = "$env:ProgramFiles\DB Browser for SQLite\DB Browser for SQLite.exe"
            $view = Start-Process $viewer "-R -t owners `"$database`"" -PassThru -WindowStyle Maximized
            Start-Sleep 7
            Mark "8.1"
            Start-Sleep 8
            Mark "cut"
            $view | Stop-Process
            $view = Start-Process $viewer "-R -t visits `"$database`"" -PassThru -WindowStyle Maximized
            Start-Sleep 7
            Mark "8.2"
            Start-Sleep 8
            Mark "cut"
            $view | Stop-Process
            Start-Sleep 2
            Remove-Item "$out\viewer.request"
        }
        if (Test-Path "$out\save.request") {
            Start-Sleep 3
            Paste $copy
            Keys "{ENTER}" 1000
            Remove-Item "$out\save.request"
        }
        if (Test-Path "$out\open.request") {
            Start-Sleep 3
            Paste $copy
            Keys "{ENTER}" 1000
            Remove-Item "$out\open.request"
        }
        Start-Sleep -Milliseconds 200
    }
    if (-not $app.HasExited) { $app | Stop-Process; throw "The demo did not finish in time" }
    if (Test-Path "$out\error.txt") { throw (Get-Content "$out\error.txt" -Raw) }
} finally {
    $ffmpeg.StandardInput.Write("q")
    $ffmpeg.WaitForExit(30000) | Out-Null
}
