[CmdletBinding()]
param(
    [string]$Jdk = ""
)

$ErrorActionPreference = 'Stop'
$projectRoot = $PSScriptRoot
$mainClass = 'delta.xiaofan.oreuipatcher.OreUIPatcher'
$classesDir = Join-Path $projectRoot 'out\package\classes'
$artifact = Join-Path $projectRoot 'dist\OreUIPatcher\OreUIPatcher.jar'

function Get-JavacVersion {
    param([string]$JavacPath)

    $previous = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    try {
        return (& $JavacPath -version 2>&1 | Out-String).Trim()
    } finally {
        $ErrorActionPreference = $previous
    }
}

function Find-Jdk8 {
    param([string]$Requested)

    $explicit = -not [string]::IsNullOrWhiteSpace($Requested)
    $candidates = @()
    if ($explicit) {
        $candidates += $Requested
    } else {
        foreach ($name in @('JDK_8', 'JDK8_HOME', 'JDK8', 'JAVA_HOME')) {
            $value = [Environment]::GetEnvironmentVariable($name)
            if ($value) {
                $candidates += $value
            }
        }
        $javacCommand = Get-Command javac.exe -ErrorAction SilentlyContinue
        if ($javacCommand -and $javacCommand.Source) {
            $candidates += (Split-Path -Parent (Split-Path -Parent $javacCommand.Source))
        }
    }

    $seen = @{}
    foreach ($candidate in $candidates) {
        if ([string]::IsNullOrWhiteSpace($candidate)) {
            continue
        }
        $clean = $candidate.Trim().Trim('"')
        try {
            $root = (Resolve-Path -LiteralPath $clean -ErrorAction Stop).Path
        } catch {
            continue
        }
        if ($seen.ContainsKey($root)) {
            continue
        }
        $seen[$root] = $true

        $javac = Join-Path $root 'bin\javac.exe'
        $jarTool = Join-Path $root 'bin\jar.exe'
        if (-not (Test-Path -LiteralPath $javac -PathType Leaf) -or
                -not (Test-Path -LiteralPath $jarTool -PathType Leaf)) {
            continue
        }

        $version = Get-JavacVersion $javac
        if ($version -match 'javac 1\.8\.') {
            return $root
        }
        if ($explicit) {
            throw "The specified JDK is not JDK 8: $root ($version)"
        }
        Write-Verbose "Skipping non-JDK8 candidate: $root ($version)"
    }

    if ($explicit) {
        throw "JDK 8 not found at: $Requested"
    }
    throw "JDK 8 not found. Pass -Jdk <path> or set JDK_8 / JDK8_HOME / JAVA_HOME to a JDK 8 installation."
}

$jdkRoot = Find-Jdk8 -Requested $Jdk
$javac = Join-Path $jdkRoot 'bin\javac.exe'
$jarTool = Join-Path $jdkRoot 'bin\jar.exe'
Write-Host "Using JDK: $jdkRoot"

$srcDir = Join-Path $projectRoot 'src'
if (-not (Test-Path -LiteralPath $srcDir -PathType Container)) {
    throw "Source directory not found: $srcDir"
}
$sources = @(Get-ChildItem -LiteralPath $srcDir -Recurse -File -Filter '*.java' |
        Sort-Object FullName | Select-Object -ExpandProperty FullName)
if ($sources.Count -eq 0) {
    throw "No Java sources found under: $srcDir"
}

if (Test-Path -LiteralPath $classesDir) {
    Remove-Item -LiteralPath $classesDir -Recurse -Force
}
New-Item -ItemType Directory -Force -Path $classesDir,(Split-Path -Parent $artifact) | Out-Null

& $javac -encoding UTF-8 -Xlint:all -d $classesDir $sources
if ($LASTEXITCODE -ne 0) {
    throw "javac failed with exit code $LASTEXITCODE"
}

foreach ($name in @('LICENSE', 'README.md')) {
    $resource = Join-Path $projectRoot $name
    if (-not (Test-Path -LiteralPath $resource -PathType Leaf)) {
        throw "Required packaging resource not found: $resource"
    }
    Copy-Item -LiteralPath $resource -Destination $classesDir -Force
}

if (Test-Path -LiteralPath $artifact) {
    Remove-Item -LiteralPath $artifact -Force
}
& $jarTool cfe $artifact $mainClass -C $classesDir .
if ($LASTEXITCODE -ne 0) {
    throw "jar failed with exit code $LASTEXITCODE"
}

$item = Get-Item -LiteralPath $artifact
$hash = (Get-FileHash -LiteralPath $artifact -Algorithm SHA256).Hash
Write-Host "Build succeeded."
Write-Host "Artifact: $($item.FullName)"
Write-Host "Size: $($item.Length) bytes"
Write-Host "SHA-256: $hash"
