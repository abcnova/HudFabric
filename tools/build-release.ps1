param(
    [Parameter(Mandatory=$true)][string]$Gradle,
    [Parameter(Mandatory=$true)][string]$JavaHome,
    [string]$OutputPath
)
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
if (!$OutputPath) { $OutputPath = Join-Path $root 'verification/1.1.1-release/exact-target-builds' }
$OutputPath = [IO.Path]::GetFullPath($OutputPath)
if (Test-Path -LiteralPath $OutputPath) { throw "Output already exists: $OutputPath" }
$targets = @('1.21','1.21.1','1.21.2','1.21.3','1.21.4','1.21.5','1.21.6','1.21.7','1.21.8','1.21.9','1.21.10','1.21.11','26.1','26.1.1','26.1.x','26.2','26.3','26.4','26.4.1')
$expectedDependency = '=' + '$' + '{minecraft_version}'
$versions = @{}
foreach ($target in $targets) {
    $project = Join-Path $root "versions/$target"
    $props = Get-Content -LiteralPath (Join-Path $project 'gradle.properties') -Raw
    $mc = [regex]::Match($props, '(?m)^minecraft_version=([^\r\n]+)')
    $index = [array]::IndexOf($targets, $target) + 1
    $mod = [regex]::Match($props, '(?m)^mod_version=([^\r\n]+)')
    if (!$mc.Success -or !$mod.Success -or $mod.Groups[1].Value -ne "1.1.1-$index") { throw "Invalid release version mapping in $target" }
    $metadata = Get-Content -LiteralPath (Join-Path $project 'src/main/resources/fabric.mod.json') -Raw | ConvertFrom-Json
    if ($metadata.id -ne 'hudfabric' -or $metadata.depends.minecraft -ne $expectedDependency) { throw "Invalid source metadata in $target" }
    if ($versions.ContainsKey($mc.Groups[1].Value)) { throw "Duplicate Minecraft target $($mc.Groups[1].Value)" }
    $versions[$mc.Groups[1].Value] = "1.1.1-$index"
}
$parent = Split-Path $OutputPath -Parent
New-Item -ItemType Directory -Force $parent | Out-Null
$stage = Join-Path $parent ('.release-stage-' + [guid]::NewGuid())
New-Item -ItemType Directory "$stage/build-logs" -Force | Out-Null
Add-Type -AssemblyName System.IO.Compression.FileSystem
$oldJava = $env:JAVA_HOME
$sums = @()
$verification = @()
try {
    foreach ($target in $targets) {
        $index = [array]::IndexOf($targets, $target) + 1
        $project = Join-Path $root "versions/$target"
        $props = Get-Content -LiteralPath (Join-Path $project 'gradle.properties') -Raw
        $mc = [regex]::Match($props, '(?m)^minecraft_version=([^\r\n]+)').Groups[1].Value
        $version = "1.1.1-$index"
        $env:JAVA_HOME = $JavaHome
        $gradleArgs = @('-p', $project, 'clean', 'build')
        if ($target -in @('26.3','26.4','26.4.1')) { $gradleArgs += 'compileGametestJava' }
        $gradleArgs += @('--max-workers=2', '--console=plain')
        $stdout = Join-Path $stage "build-logs/$target.log"
        & $Gradle @gradleArgs *> $stdout
        if ($LASTEXITCODE -ne 0) { throw "Build failed for $target. Log: $stdout" }
        $source = Join-Path $project "build/libs/HudFabric-$version.jar"
        if (!(Test-Path -LiteralPath $source)) { throw "Missing $source" }
        $zip = [IO.Compression.ZipFile]::OpenRead($source)
        try {
            $entry = $zip.GetEntry('fabric.mod.json')
            if (!$entry) { throw "Missing Fabric metadata: $source" }
            $reader = [IO.StreamReader]::new($entry.Open())
            try { $meta = $reader.ReadToEnd() | ConvertFrom-Json } finally { $reader.Dispose() }
            if ($meta.id -ne 'hudfabric' -or $meta.version -ne $version -or
                $meta.depends.minecraft -ne "=$mc" -or !$meta.depends.fabricloader -or
                !$zip.GetEntry('dev/nova/hudfabric/HudFabricClient.class') -or !$zip.GetEntry('hudfabric.mixins.json')) {
                throw "Invalid JAR metadata: $source"
            }
        } finally { $zip.Dispose() }
        $name = "HudFabric-$version-$mc.jar"
        $destination = Join-Path $stage $name
        Copy-Item -LiteralPath $source -Destination $destination
        $hash = (Get-FileHash -LiteralPath $destination -Algorithm SHA256).Hash.ToLowerInvariant()
        $sums += "$hash  $name"
        $verification += [ordered]@{ file=$name; version=$version; minecraft=$mc; sha256=$hash }
        Write-Output "PASS $target"
    }
    [IO.File]::WriteAllLines((Join-Path $stage 'SHA256SUMS.txt'), [string[]]$sums, [Text.UTF8Encoding]::new($false))
    $json = ConvertTo-Json -InputObject @($verification) -Depth 4
    [IO.File]::WriteAllText((Join-Path $stage 'verification.json'), $json, [Text.UTF8Encoding]::new($false))
    if (Test-Path -LiteralPath $OutputPath) { throw "Output appeared during build: $OutputPath" }
    Move-Item -LiteralPath $stage -Destination $OutputPath
    Write-Output "Verified 19 exact-version JARs: $OutputPath"
} catch {
    Write-Error "Build failed. Staging and logs remain at $stage. $_" -ErrorAction Continue
    exit 1
} finally {
    $env:JAVA_HOME = $oldJava
}