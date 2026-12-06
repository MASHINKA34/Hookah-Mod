$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Drawing
$jobId = [guid]::NewGuid().ToString("N").Substring(0, 8)
$timer = [Diagnostics.Stopwatch]::StartNew()

function Write-AtlasLog([string]$level, [string]$message) {
    $thresholds = @{ debug = 0; info = 1; warn = 2; error = 3 }
    $threshold = if ($env:LOG_LEVEL -and $thresholds.ContainsKey($env:LOG_LEVEL)) { $thresholds[$env:LOG_LEVEL] } else { 1 }
    if ($thresholds[$level] -ge $threshold) {
        Write-Information ("{0:yyyy-MM-dd HH:mm:ss.fff} {1} hookah.atlas job={2} {3}" -f (Get-Date), $level, $jobId, $message) -InformationAction Continue
    }
}

$root = Split-Path -Parent $PSScriptRoot
$sourcePath = Join-Path $root "src/main/resources/assets/hookahmod/textures/block/hookah.png"
$outputDir = Join-Path $root "src/main/resources/assets/hookahmod/textures/block"

$tiers = @{
    leather = @{
        Shadow = [System.Drawing.Color]::FromArgb(0x3a, 0x20, 0x12)
        Mid = [System.Drawing.Color]::FromArgb(0x7a, 0x45, 0x24)
        High = [System.Drawing.Color]::FromArgb(0xb8, 0x75, 0x3a)
        Top = [System.Drawing.Color]::FromArgb(0xe1, 0xad, 0x72)
    }
    gold = @{
        Shadow = [System.Drawing.Color]::FromArgb(0x5c, 0x3d, 0x00)
        Mid = [System.Drawing.Color]::FromArgb(0xb8, 0x86, 0x0b)
        High = [System.Drawing.Color]::FromArgb(0xff, 0xd5, 0x4a)
        Top = [System.Drawing.Color]::FromArgb(0xff, 0xf3, 0xb0)
    }
    iron = @{
        Shadow = [System.Drawing.Color]::FromArgb(0x3a, 0x3a, 0x3a)
        Mid = [System.Drawing.Color]::FromArgb(0x6b, 0x6b, 0x6b)
        High = [System.Drawing.Color]::FromArgb(0xc8, 0xc8, 0xc8)
        Top = [System.Drawing.Color]::FromArgb(0xee, 0xee, 0xee)
    }
    diamond = @{
        Shadow = [System.Drawing.Color]::FromArgb(0x1f, 0x6e, 0x6e)
        Mid = [System.Drawing.Color]::FromArgb(0x4a, 0xd6, 0xd6)
        High = [System.Drawing.Color]::FromArgb(0x9f, 0xf5, 0xf5)
        Top = [System.Drawing.Color]::FromArgb(0xdd, 0xff, 0xff)
    }
    netherite = @{
        Shadow = [System.Drawing.Color]::FromArgb(0x2a, 0x24, 0x28)
        Mid = [System.Drawing.Color]::FromArgb(0x3b, 0x35, 0x39)
        High = [System.Drawing.Color]::FromArgb(0x5a, 0x52, 0x58)
        Top = [System.Drawing.Color]::FromArgb(0x9a, 0x90, 0x9a)
    }
}

$regions = @(
    @{ X1 = 0.0; Y1 = 4.0; X2 = 6.0; Y2 = 8.0 },
    @{ X1 = 2.0; Y1 = 1.25; X2 = 4.25; Y2 = 3.0 },
    @{ X1 = 10.0; Y1 = 4.0; X2 = 12.0; Y2 = 4.75 },
    @{ X1 = 6.0; Y1 = 4.0; X2 = 8.0; Y2 = 5.5 },
    @{ X1 = 6.0; Y1 = 7.0; X2 = 8.0; Y2 = 10.0 },
    @{ X1 = 8.0; Y1 = 8.5; X2 = 10.0; Y2 = 10.0 }
)

# The hand-painted shaft, tray, socket and bowl share this ramp in the lower atlas.
# The two shoulder swatches are sampled from the regular glass texture by every block model.
$metalRamp = @(0x26292a, 0x34393a, 0x434a4b, 0x535b5c, 0x646d6e, 0x7d8584)
$finishRamps = @{
    leather   = @(0x352116, 0x4b3021, 0x62412c, 0x7b5137, 0x936648, 0xac8059)
    gold      = @(0x4e3714, 0x695020, 0x856624, 0xa48031, 0xbd9a42, 0xd4b665)
    iron      = @(0x33393b, 0x464f52, 0x5d686b, 0x788588, 0x95a0a0, 0xadb6b4)
    diamond   = @(0x163e43, 0x20575c, 0x28777b, 0x38989b, 0x59b2b1, 0x80cbc7)
    netherite = @(0x28242b, 0x352e38, 0x463b47, 0x574b58, 0x6c5e6a, 0x867684)
}

function Test-Region($x, $y, $width, $height) {
    $u = ($x + 0.5) * 16.0 / $width
    $v = ($y + 0.5) * 16.0 / $height
    foreach ($region in $regions) {
        if ($u -ge $region.X1 -and $u -lt $region.X2 -and $v -ge $region.Y1 -and $v -lt $region.Y2) {
            return $true
        }
    }
    return $false
}

function Get-RemappedColor($color, $palette) {
    if ($color.A -eq 0) {
        return $color
    }
    $light = (0.299 * $color.R + 0.587 * $color.G + 0.114 * $color.B) / 255.0
    if ($light -lt 0.24) {
        $target = $palette.Shadow
    } elseif ($light -lt 0.52) {
        $target = $palette.Mid
    } elseif ($light -lt 0.78) {
        $target = $palette.High
    } else {
        $target = $palette.Top
    }
    $alpha = if ($color.A -lt 255) { [Math]::Max($color.A, 210) } else { 255 }
    return [System.Drawing.Color]::FromArgb($alpha, $target.R, $target.G, $target.B)
}

Write-AtlasLog info "Loading standard hookah texture path=$sourcePath tiers=$($tiers.Count)"
$source = $null
try {
    $source = [System.Drawing.Bitmap]::new($sourcePath)
    foreach ($tier in $tiers.Keys) {
        $remap = @{}
        for ($i = 0; $i -lt $metalRamp.Count; $i++) {
            $rgb = $finishRamps[$tier][$i]
            $remap[$metalRamp[$i]] = [System.Drawing.Color]::FromArgb(255, ($rgb -shr 16), (($rgb -shr 8) -band 255), ($rgb -band 255))
        }
        Write-AtlasLog debug "Painting tier=$tier width=$($source.Width) height=$($source.Height)"
        $copy = [System.Drawing.Bitmap]::new($source.Width, $source.Height, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
        $targetPath = Join-Path $outputDir "hookah_$tier.png"
        $temporary = "$targetPath.$jobId.tmp"
        try {
            for ($y = 0; $y -lt $source.Height; $y++) {
                for ($x = 0; $x -lt $source.Width; $x++) {
                    $color = $source.GetPixel($x, $y)
                    if ($y * 64 -ge 40 * $source.Height) {
                        $rgb = $color.ToArgb() -band 0xffffff
                        if ($color.A -ne 0 -and $remap.ContainsKey($rgb)) {
                            $color = $remap[$rgb]
                        } elseif ($rgb -in 0x97cdd2, 0xa1d5d9) {
                            $color = [System.Drawing.Color]::FromArgb(0)
                        }
                    } elseif (Test-Region $x $y $source.Width $source.Height) {
                        $color = Get-RemappedColor $color $tiers[$tier]
                    }
                    $copy.SetPixel($x, $y, $color)
                }
            }
            $copy.Save($temporary, [System.Drawing.Imaging.ImageFormat]::Png)
            Move-Item -LiteralPath $temporary -Destination $targetPath -Force
            Write-AtlasLog info "Saved tier=$tier path=$targetPath"
        } finally {
            $copy.Dispose()
            if ([IO.File]::Exists($temporary)) { [IO.File]::Delete($temporary) }
        }
    }
    Write-AtlasLog info "Finished tier atlases tiers=$($tiers.Count) elapsedMs=$($timer.ElapsedMilliseconds)"
} catch {
    Write-AtlasLog error "Recolour failed source=$sourcePath tier=$tier target=$targetPath elapsedMs=$($timer.ElapsedMilliseconds) error=$($_.Exception.ToString()) location=$($_.ScriptStackTrace)"
    throw
} finally {
    if ($null -ne $source) { $source.Dispose() }
}
