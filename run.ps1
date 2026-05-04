$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$jdkRoot = Get-ChildItem -LiteralPath (Join-Path $projectRoot 'tools') -Directory |
    Where-Object { Test-Path (Join-Path $_.FullName 'bin\java.exe') -and Test-Path (Join-Path $_.FullName 'bin\javac.exe') } |
    Select-Object -First 1

if (-not $jdkRoot) {
    throw 'JDK not found. Expected tools\jdk-...\bin\java.exe and javac.exe'
}

$javac = Join-Path $jdkRoot.FullName 'bin\javac.exe'
$java = Join-Path $jdkRoot.FullName 'bin\java.exe'
$out = Join-Path $projectRoot 'out'
$source = Join-Path $projectRoot 'src\penalty'

if (Test-Path $out) {
    Remove-Item -LiteralPath $out -Recurse -Force
}
New-Item -ItemType Directory -Force -Path $out | Out-Null
& $javac -encoding UTF-8 -d $out (Get-ChildItem -LiteralPath $source -Filter '*.java' | ForEach-Object { $_.FullName })
& $java -cp $out penalty.Main
