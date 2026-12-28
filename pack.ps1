[CmdletBinding()]
param(
    [string]$Jdk = ""
)

$ErrorActionPreference = 'Stop'
$projectRoot = $PSScriptRoot
$buildScript = Join-Path $projectRoot 'build.ps1'
$packDir = Join-Path $projectRoot 'pack'
$jarPath = Join-Path $projectRoot 'dist\OreUIPatcher\OreUIPatcher.jar'
$patcherSource = Join-Path $projectRoot 'src\delta\xiaofan\oreuipatcher\OreUIPatcher.java'

if (-not (Test-Path -LiteralPath $buildScript -PathType Leaf)) {
    throw "Build script not found: $buildScript"
}
if (-not (Test-Path -LiteralPath $packDir -PathType Container)) {
    throw "Pack directory not found: $packDir"
}
if (-not (Test-Path -LiteralPath $patcherSource -PathType Leaf)) {
    throw "Main source not found: $patcherSource"
}

# Read VERSION from the main class so the archive name always follows the code.
$sourceText = [System.IO.File]::ReadAllText($patcherSource)
$versionMatch = [regex]::Match(
    $sourceText,
    'public\s+static\s+final\s+String\s+VERSION\s*=\s*"([^"]+)"\s*;')
if (-not $versionMatch.Success) {
    throw "Could not read VERSION from: $patcherSource"
}
$version = $versionMatch.Groups[1].Value
if ([string]::IsNullOrWhiteSpace($version) -or
        $version.IndexOfAny([System.IO.Path]::GetInvalidFileNameChars()) -ge 0) {
    throw "Invalid VERSION value for a file name: $version"
}

$packFiles = @(Get-ChildItem -LiteralPath $packDir -File | Sort-Object Name)
foreach ($required in @('HowToUse.txt', 'OreUIPatcher.bat', 'OreUIPatcher.ps1')) {
    if (-not ($packFiles | Where-Object { $_.Name -eq $required })) {
        throw "Required pack file not found: $(Join-Path $packDir $required)"
    }
}
$textCount = @($packFiles | Where-Object { $_.Extension -eq '.txt' }).Count
if ($textCount -lt 2) {
    throw "Expected both instruction text files under: $packDir"
}

$buildArgs = @{}
if (-not [string]::IsNullOrWhiteSpace($Jdk)) {
    $buildArgs['Jdk'] = $Jdk
}
Write-Host 'Running build.ps1...'
& $buildScript @buildArgs
if (-not (Test-Path -LiteralPath $jarPath -PathType Leaf)) {
    throw "Built JAR not found after build.ps1: $jarPath"
}

$jarFile = Get-Item -LiteralPath $jarPath
$packageFiles = @($jarFile) + $packFiles
$zipName = 'OreUIPatcher-' + $version + '.zip'
$zipPath = Join-Path $projectRoot ('dist\' + $zipName)
$zipDir = Split-Path -Parent $zipPath
if (-not (Test-Path -LiteralPath $zipDir -PathType Container)) {
    New-Item -ItemType Directory -Force -Path $zipDir | Out-Null
}
if (Test-Path -LiteralPath $zipPath) {
    Remove-Item -LiteralPath $zipPath -Force
}

Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem
$archive = [System.IO.Compression.ZipFile]::Open(
    $zipPath, [System.IO.Compression.ZipArchiveMode]::Create)
try {
    foreach ($file in $packageFiles) {
        [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile(
            $archive, $file.FullName, $file.Name,
            [System.IO.Compression.CompressionLevel]::Optimal) | Out-Null
    }
} finally {
    $archive.Dispose()
}

$zipItem = Get-Item -LiteralPath $zipPath
$hash = (Get-FileHash -LiteralPath $zipPath -Algorithm SHA256).Hash
Write-Host "Pack succeeded."
Write-Host "Version: $version"
Write-Host "Archive: $($zipItem.FullName)"
Write-Host "Size: $($zipItem.Length) bytes"
Write-Host "SHA-256: $hash"
Write-Host "Contents:"
foreach ($file in $packageFiles) {
    Write-Host ("  " + $file.Name)
}
