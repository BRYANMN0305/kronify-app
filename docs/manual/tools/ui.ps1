param(
    [string]$Action = "dump",
    [string]$Name = "",
    [string]$Text = ""
)

$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
$outDir = "C:\Users\iryur\AndroidStudioProjects\kronify-app\docs\manual\capturas"

function Get-UiXml {
    & $adb shell uiautomator dump /sdcard/ui.xml 2>&1 | Out-Null
    return (& $adb shell cat /sdcard/ui.xml) -join ""
}

function Save-Shot([string]$file) {
    & $adb shell screencap -p /sdcard/shot.png 2>&1 | Out-Null
    & $adb pull /sdcard/shot.png "$outDir\$file" 2>&1 | Out-Null
    Write-Output "saved $outDir\$file"
}

switch ($Action) {
    "shot" {
        Save-Shot $Name
    }
    "wait" {
        Start-Sleep -Seconds ([int]$Name)
    }
    "tap" {
        # Text-based tap: find node whose text or content-desc equals/contains Text
        $xml = Get-UiXml
        $pattern = [regex]::Escape($Text)
        $matches = [regex]::Matches($xml, '<node[^>]*?(?:text="([^"]*)"|content-desc="([^"]*)")[^>]*?bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"[^>]*?>')
        $found = $false
        foreach ($m in $matches) {
            $t1 = $m.Groups[1].Value
            $t2 = $m.Groups[2].Value
            $label = if ($t1) { $t1 } else { $t2 }
            if ($label -and ($label -like "*$Text*")) {
                $x1 = [int]$m.Groups[3].Value; $y1 = [int]$m.Groups[4].Value
                $x2 = [int]$m.Groups[5].Value; $y2 = [int]$m.Groups[6].Value
                $cx = [int](($x1 + $x2) / 2); $cy = [int](($y1 + $y2) / 2)
                & $adb shell input tap $cx $cy
                Write-Output "tapped '$label' at $cx,$cy"
                $found = $true
                break
            }
        }
        if (-not $found) { Write-Output "NOT FOUND: $Text" }
    }
    "find" {
        $xml = Get-UiXml
        $matches = [regex]::Matches($xml, '<node[^>]*?(?:text="([^"]*)"|content-desc="([^"]*)")[^>]*?bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"[^>]*?>')
        foreach ($m in $matches) {
            $t1 = $m.Groups[1].Value
            $t2 = $m.Groups[2].Value
            $label = if ($t1) { $t1 } else { $t2 }
            if ($label) {
                Write-Output ("{0}  [{1},{2}][{3},{4}]" -f $label, $m.Groups[3].Value, $m.Groups[4].Value, $m.Groups[5].Value, $m.Groups[6].Value)
            }
        }
    }
    "texts" {
        $xml = Get-UiXml
        $matches = [regex]::Matches($xml, 'text="([^"]+)"')
        $seen = @{}
        foreach ($m in $matches) {
            $v = $m.Groups[1].Value
            if (-not $seen.ContainsKey($v)) { $seen[$v] = $true; Write-Output $v }
        }
    }
}
