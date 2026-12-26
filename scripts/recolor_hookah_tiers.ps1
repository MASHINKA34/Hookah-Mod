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

# The tray, socket, shaft and bowl share these six metal shades across the entire atlas.
# Preserve the glass reflections and the dark socket interior on every tier.
$metalRamp = @(0x26292a, 0x34393a, 0x434a4b, 0x535b5c, 0x646d6e, 0x7d8584)
$tiers = @{
    leather   = @(0x352116, 0x4b3021, 0x62412c, 0x7b5137, 0x936648, 0xac8059)
    gold      = @(0x4e3714, 0x695020, 0x856624, 0xa48031, 0xbd9a42, 0xd4b665)
    iron      = @(0x33393b, 0x464f52, 0x5d686b, 0x788588, 0x95a0a0, 0xadb6b4)
    diamond   = @(0x163e43, 0x20575c, 0x28777b, 0x38989b, 0x59b2b1, 0x80cbc7)
    netherite = @(0x28242b, 0x352e38, 0x463b47, 0x574b58, 0x6c5e6a, 0x867684)
}

Write-AtlasLog info "Loading standard hookah texture path=$sourcePath tiers=$($tiers.Count)"
$source = $null
try {
    $source = [System.Drawing.Bitmap]::new($sourcePath)
    foreach ($tier in $tiers.Keys) {
        $remap = @{}
        for ($i = 0; $i -lt $metalRamp.Count; $i++) {
            $rgb = $tiers[$tier][$i]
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
                    $rgb = $color.ToArgb() -band 0xffffff
                    if ($color.A -ne 0 -and $remap.ContainsKey($rgb)) {
                        $color = $remap[$rgb]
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
