param(
    [Parameter(Mandatory=$true)][string]$Gradle,
    [Parameter(Mandatory=$true)][string]$Java21Home,
    [Parameter(Mandatory=$true)][string]$Java25Home,
    [string]$OutputPath
)
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
if (!$OutputPath) { $OutputPath = Join-Path $root 'artifacts/1.1.1-SNAPSHOT-grouped' }
$OutputPath = [IO.Path]::GetFullPath($OutputPath)
if (Test-Path -LiteralPath $OutputPath) { throw "Output already exists: $OutputPath" }
$groups = @(
    @{N=1; Label='1.21-1.21.1'; Range='>=1.21 <=1.21.1'; Targets=@('1.21','1.21.1')},
    @{N=2; Label='1.21.2-1.21.5'; Range='>=1.21.2 <=1.21.5'; Targets=@('1.21.2','1.21.3','1.21.4','1.21.5')},
    @{N=3; Label='1.21.6-1.21.7'; Range='>=1.21.6 <=1.21.7'; Targets=@('1.21.6','1.21.7')},
    @{N=4; Label='1.21.8'; Range='=1.21.8'; Targets=@('1.21.8')},
    @{N=5; Label='1.21.9-1.21.10'; Range='>=1.21.9 <=1.21.10'; Targets=@('1.21.9','1.21.10')},
    @{N=6; Label='1.21.11'; Range='=1.21.11'; Targets=@('1.21.11')},
    @{N=7; Label='26.1-26.1.2'; Range='>=26.1 <=26.1.2'; Targets=@('26.1','26.1.1','26.1.x')},
    @{N=8; Label='26.2'; Range='=26.2'; Targets=@('26.2')},
    @{N=9; Label='26.3'; Range='=26.3'; Targets=@('26.3')},
    @{N=10; Label='26.4'; Range='=26.4'; Targets=@('26.4')}
)
# Validate every source version before building. Never silently rewrite versions.
foreach ($group in $groups) {
    $expected = "1.1.1-$($group.N)-SNAPSHOT"
    foreach ($target in $group.Targets) {
        $props = Get-Content -LiteralPath (Join-Path $root "versions/$target/gradle.properties") -Raw
        $matchesVersion = [regex]::Matches($props, '(?m)^mod_version=([^\r\n]+)')
        if ($matchesVersion.Count -ne 1 -or $matchesVersion[0].Groups[1].Value -ne $expected) {
            throw "Version mismatch in $target; expected $expected"
        }
    }
}
$parent = Split-Path $OutputPath -Parent
New-Item -ItemType Directory -Force $parent | Out-Null
$stage = Join-Path $parent ('.snapshot-stage-' + [guid]::NewGuid())
New-Item -ItemType Directory "$stage/build-logs" -Force | Out-Null
Add-Type -AssemblyName System.IO.Compression.FileSystem
$oldJava = $env:JAVA_HOME
try {
    $sums = @()
    foreach ($group in $groups) {
        $version = "1.1.1-$($group.N)-SNAPSHOT"
        foreach ($target in $group.Targets) {
            $project = Join-Path $root "versions/$target"
            $env:JAVA_HOME = if ($target.StartsWith('26.')) { $Java25Home } else { $Java21Home }
            $tasks = 'clean build'
            if ($target -in @('26.3','26.4')) { $tasks += ' compileGametestJava' }
            $stdout = Join-Path $stage "build-logs/$target.log"
            $stderr = Join-Path $stage "build-logs/$target.stderr.log"
            $argsLine = "-p `"$project`" $tasks --max-workers=2 --console=plain"
            $process = Start-Process -FilePath $Gradle -ArgumentList $argsLine -RedirectStandardOutput $stdout -RedirectStandardError $stderr -NoNewWindow -PassThru
            $process.WaitForExit()
            if ($process.ExitCode -ne 0) { throw "Build failed for $target. Logs: $stage/build-logs" }
            Write-Output "PASS $target"
        }
        $representative = $group.Targets[0]
        $source = Join-Path $root "versions/$representative/build/libs/HudFabric-$version.jar"
        if (!(Test-Path -LiteralPath $source)) { throw "Missing $source" }
        $zip = [IO.Compression.ZipFile]::OpenRead($source)
        try {
            $entry = $zip.GetEntry('fabric.mod.json')
            if (!$entry) { throw "Missing Fabric metadata: $source" }
            $reader = [IO.StreamReader]::new($entry.Open())
            try { $meta = $reader.ReadToEnd() | ConvertFrom-Json } finally { $reader.Dispose() }
            if ($meta.id -ne 'hudfabric' -or $meta.version -ne $version -or
                $meta.depends.minecraft -ne $group.Range -or !$meta.depends.fabricloader -or
                !$zip.GetEntry('dev/nova/hudfabric/HudFabricClient.class') -or !$zip.GetEntry('hudfabric.mixins.json')) {
                throw "Invalid JAR metadata: $source"
            }
        } finally { $zip.Dispose() }
        $name = "HudFabric-$version-$($group.Label).jar"
        $destination = Join-Path $stage $name
        Copy-Item -LiteralPath $source -Destination $destination
        $hash = (Get-FileHash -LiteralPath $destination -Algorithm SHA256).Hash.ToLowerInvariant()
        $sums += "$hash  $name"
    }
    [IO.File]::WriteAllLines((Join-Path $stage 'SHA256SUMS.txt'), [string[]]$sums, [Text.UTF8Encoding]::new($false))
    if (Test-Path -LiteralPath $OutputPath) { throw "Output appeared during build: $OutputPath" }
    Move-Item -LiteralPath $stage -Destination $OutputPath
    Write-Output "Verified 10 grouped JARs: $OutputPath"
} catch {
    Write-Error "Build failed. Staging and logs remain at $stage. $_" -ErrorAction Continue
    exit 1
} finally {
    $env:JAVA_HOME = $oldJava
}
