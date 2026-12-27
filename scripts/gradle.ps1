param([Parameter(ValueFromRemainingArguments = $true)][string[]]$GradleArgs)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
function Get-CompatJavaHome([int]$Version) {
    $jdk = Get-ChildItem (Join-Path $root '.tools') -Directory -Filter "jdk-$Version*" | Select-Object -First 1
    if (!$jdk) { throw "Missing JDK $Version. Run python scripts/bootstrap.py." }
    return $jdk.FullName
}
if (!$env:JAVA_HOME) { $env:JAVA_HOME = Get-CompatJavaHome 25 }
if (!$env:SOULCATCHER_GAME_JAVA) { $env:SOULCATCHER_GAME_JAVA = Get-CompatJavaHome 17 }
if (!$env:GRADLE_USER_HOME) { $env:GRADLE_USER_HOME = Join-Path $root '.gradle-user-home' }
& (Join-Path $root 'gradlew.bat') @GradleArgs
exit $LASTEXITCODE
