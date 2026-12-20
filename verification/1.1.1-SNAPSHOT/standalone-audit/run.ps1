param(
    [Parameter(Mandatory=$true)][string]$Classes,
    [Parameter(Mandatory=$true)][string]$GsonJar,
    [string]$JavaHome = $env:JAVA_HOME
)
$ErrorActionPreference = 'Stop'
if (!$JavaHome) { throw 'Set JAVA_HOME to JDK 25.' }
$work = Join-Path ([IO.Path]::GetTempPath()) ('hudfabric-audit-' + [guid]::NewGuid())
New-Item -ItemType Directory -Force "$work/classes","$work/config" | Out-Null
$src = Join-Path $PSScriptRoot 'src'
& "$JavaHome/bin/javac" -encoding UTF-8 -cp "$Classes;$GsonJar" -d "$work/classes" "$src/net/fabricmc/loader/api/FabricLoader.java" "$src/dev/nova/hudfabric/HudFabricClient.java" "$src/SnapshotAudit.java"
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& "$JavaHome/bin/java" "-Daudit.config=$work/config" -cp "$work/classes;$Classes;$GsonJar" SnapshotAudit
exit $LASTEXITCODE
