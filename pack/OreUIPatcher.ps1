$ErrorActionPreference = 'Stop'

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$jar = Join-Path $scriptDir 'OreUIPatcher.jar'

if (-not (Test-Path -LiteralPath $jar -PathType Leaf)) {
    [Console]::Error.WriteLine('OreUIPatcher.jar was not found next to this launcher.')
    [Console]::Error.WriteLine('Please keep OreUIPatcher.jar and OreUIPatcher.ps1 in the same folder.')
    exit 1
}

$javaCommand = Get-Command java.exe -ErrorAction SilentlyContinue
if (-not $javaCommand) {
    [Console]::Error.WriteLine('Java was not found. Please install Java 8 and make sure java.exe is in PATH.')
    exit 1
}

& $javaCommand.Source '-Dfile.encoding=UTF-8' '-jar' $jar @args
exit $LASTEXITCODE
