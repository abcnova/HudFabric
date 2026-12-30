param(
    [Parameter(Mandatory=$true)][string]$InputPath,
    [Parameter(Mandatory=$true)][string]$OutputPath
)
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
$InputPath = [IO.Path]::GetFullPath($InputPath)
$OutputPath = [IO.Path]::GetFullPath($OutputPath)
if (!(Test-Path -LiteralPath $InputPath -PathType Container)) { throw "Missing exact-target build folder: $InputPath" }
if (Test-Path -LiteralPath $OutputPath) { throw "Output already exists: $OutputPath" }
$targets = @(
    @{Minecraft='1.21'; Project='1.21'; Version='1.1.1-1'},
    @{Minecraft='1.21.1'; Project='1.21.1'; Version='1.1.1-2'},
    @{Minecraft='1.21.2'; Project='1.21.2'; Version='1.1.1-3'},
    @{Minecraft='1.21.3'; Project='1.21.3'; Version='1.1.1-4'},
    @{Minecraft='1.21.4'; Project='1.21.4'; Version='1.1.1-5'},
    @{Minecraft='1.21.5'; Project='1.21.5'; Version='1.1.1-6'},
    @{Minecraft='1.21.6'; Project='1.21.6'; Version='1.1.1-7'},
    @{Minecraft='1.21.7'; Project='1.21.7'; Version='1.1.1-8'},
    @{Minecraft='1.21.8'; Project='1.21.8'; Version='1.1.1-9'},
    @{Minecraft='1.21.9'; Project='1.21.9'; Version='1.1.1-10'},
    @{Minecraft='1.21.10'; Project='1.21.10'; Version='1.1.1-11'},
    @{Minecraft='1.21.11'; Project='1.21.11'; Version='1.1.1-12'},
    @{Minecraft='26.1'; Project='26.1'; Version='1.1.1-13'},
    @{Minecraft='26.1.1'; Project='26.1.1'; Version='1.1.1-14'},
    @{Minecraft='26.1.2'; Project='26.1.x'; Version='1.1.1-15'},
    @{Minecraft='26.2'; Project='26.2'; Version='1.1.1-16'},
    @{Minecraft='26.3'; Project='26.3'; Version='1.1.1-17'},
    @{Minecraft='26.4'; Project='26.4'; Version='1.1.1-18'},
    @{Minecraft='26.4.1'; Project='26.4.1'; Version='1.1.1-19'}
)
Add-Type -AssemblyName System.IO.Compression.FileSystem
function Get-PayloadFingerprint {
    param([string]$Path)
    $archive = [IO.Compression.ZipFile]::OpenRead($Path)
    try {
        $rows = foreach ($entry in ($archive.Entries | Where-Object { $_.FullName -notin @('fabric.mod.json', 'META-INF/MANIFEST.MF') } | Sort-Object FullName)) {
            if ($entry.FullName -match '^assets/hudfabric/lang/[^/]+\.json$') {
                $inputStream = $entry.Open()
                try {
                    $reader = [IO.StreamReader]::new($inputStream)
                    try { $translations = $reader.ReadToEnd() | ConvertFrom-Json -AsHashtable } finally { $reader.Dispose() }
                } finally { $inputStream.Dispose() }
                $canonical = [ordered]@{}
                foreach ($key in ($translations.Keys | Sort-Object -CaseSensitive)) { $canonical[$key] = $translations[$key] }
                $canonicalText = ConvertTo-Json -InputObject $canonical -Compress
                $digest = [Security.Cryptography.SHA256]::HashData([Text.Encoding]::UTF8.GetBytes($canonicalText))
            } else {
                $inputStream = $entry.Open()
                $memory = [IO.MemoryStream]::new()
                try { $inputStream.CopyTo($memory); $digest = [Security.Cryptography.SHA256]::HashData($memory.ToArray()) } finally { $inputStream.Dispose(); $memory.Dispose() }
            }
            $entry.FullName + ' ' + [Convert]::ToHexString($digest).ToLowerInvariant()
        }
        $data = [Text.Encoding]::UTF8.GetBytes([string]::Join([Environment]::NewLine, [string[]]$rows))
        $sha = [Security.Cryptography.SHA256]::Create()
        try { return [Convert]::ToHexString($sha.ComputeHash($data)).ToLowerInvariant() } finally { $sha.Dispose() }
    } finally { $archive.Dispose() }
}
function Set-ArchiveText {
    param([IO.Compression.ZipArchive]$Archive, [string]$EntryName, [string]$Contents)
    $oldEntry = $Archive.GetEntry($EntryName)
    if (!$oldEntry) { throw "Missing ZIP entry $EntryName" }
    $oldEntry.Delete()
    $newEntry = $Archive.CreateEntry($EntryName, [IO.Compression.CompressionLevel]::Optimal)
    $stream = $newEntry.Open()
    try {
        $writer = [IO.StreamWriter]::new($stream, [Text.UTF8Encoding]::new($false))
        try { $writer.Write($Contents) } finally { $writer.Dispose() }
    } finally { $stream.Dispose() }
}
$indexed = @()
foreach ($target in $targets) {
    $source = Join-Path (Split-Path $PSScriptRoot -Parent) "versions/$($target.Project)/build/libs/HudFabric-$($target.Version).jar"
    if (!(Test-Path -LiteralPath $source)) { throw "Missing built JAR for $($target.Minecraft): $source" }
    $indexed += [pscustomobject]@{
        Minecraft = $target.Minecraft
        Project = $target.Project
        Version = $target.Version
        Source = $source
        Payload = Get-PayloadFingerprint $source
    }
}
$groups = @()
foreach ($target in $indexed) {
    if ($groups.Count -gt 0 -and $groups[-1].Payload -eq $target.Payload) {
        $groups[-1].Targets += $target
    } else {
        $groups += [pscustomobject]@{ Payload=$target.Payload; Targets=@($target) }
    }
}
$parent = Split-Path $OutputPath -Parent
New-Item -ItemType Directory -Force $parent | Out-Null
$stage = Join-Path $parent ('.release-group-stage-' + [guid]::NewGuid())
New-Item -ItemType Directory -Force $stage | Out-Null
$sums = @()
$verification = @()
try {
    for ($i=0; $i -lt $groups.Count; $i++) {
        $group = $groups[$i]
        $number = $i + 1
        $version = "1.1.1-$number"
        $first = $group.Targets[0].Minecraft
        $last = $group.Targets[-1].Minecraft
        $range = if ($group.Targets.Count -eq 1) { "=$first" } else { ">=$first <=$last" }
        $name = if ($group.Targets.Count -eq 1) {
            "HudFabric-$version-$first.jar"
        } else {
            "HudFabric-$version-$first-$last.jar"
        }
        $destination = Join-Path $stage $name
        Copy-Item -LiteralPath $group.Targets[0].Source -Destination $destination
        $archive = [IO.Compression.ZipFile]::Open($destination, [IO.Compression.ZipArchiveMode]::Update)
        try {
            $metaEntry = $archive.GetEntry('fabric.mod.json')
            $reader = [IO.StreamReader]::new($metaEntry.Open())
            try { $meta = $reader.ReadToEnd() | ConvertFrom-Json } finally { $reader.Dispose() }
            $meta.version = $version
            $meta.depends.minecraft = $range
            Set-ArchiveText $archive 'fabric.mod.json' (ConvertTo-Json -InputObject $meta -Depth 16)
            $manifestEntry = $archive.GetEntry('META-INF/MANIFEST.MF')
            if ($manifestEntry) {
                $reader = [IO.StreamReader]::new($manifestEntry.Open())
                try { $manifest = $reader.ReadToEnd() } finally { $reader.Dispose() }
                $manifest = [regex]::Replace($manifest, '(?m)^Implementation-Version: [^\r\n]+', "Implementation-Version: $version")
                Set-ArchiveText $archive 'META-INF/MANIFEST.MF' $manifest
            }
        } finally { $archive.Dispose() }
        $packagedPayload = Get-PayloadFingerprint $destination
        if ($packagedPayload -ne $group.Payload) { throw "Packaging altered compiled payload for group $number" }
        $verify = [IO.Compression.ZipFile]::OpenRead($destination)
        try {
            $reader = [IO.StreamReader]::new($verify.GetEntry('fabric.mod.json').Open())
            try { $check = $reader.ReadToEnd() | ConvertFrom-Json } finally { $reader.Dispose() }
            if ($check.version -ne $version -or $check.depends.minecraft -ne $range -or
                !$verify.GetEntry('dev/nova/hudfabric/HudFabricClient.class') -or !$verify.GetEntry('hudfabric.mixins.json')) {
                throw "Packaged metadata mismatch: $name"
            }
        } finally { $verify.Dispose() }
        $hash = (Get-FileHash -LiteralPath $destination -Algorithm SHA256).Hash.ToLowerInvariant()
        $sums += "$hash  $name"
        $verification += [ordered]@{
            file = $name
            version = $version
            minecraft = @($group.Targets | ForEach-Object Minecraft)
            minecraftRange = $range
            sha256 = $hash
            compiledPayload = $group.Payload
        }
        Write-Output "PASS $name"
    }
    [IO.File]::WriteAllLines((Join-Path $stage 'SHA256SUMS.txt'), [string[]]$sums, [Text.UTF8Encoding]::new($false))
    $json = ConvertTo-Json -InputObject @($verification) -Depth 6
    [IO.File]::WriteAllText((Join-Path $stage 'verification.json'), $json, [Text.UTF8Encoding]::new($false))
    if (Test-Path -LiteralPath $OutputPath) { throw "Output appeared during packaging: $OutputPath" }
    Move-Item -LiteralPath $stage -Destination $OutputPath
    Write-Output "Verified $($groups.Count) compatibility groups from $($targets.Count) exact-target builds: $OutputPath"
} catch {
    Write-Error "Packaging failed. Stage remains at $stage. $_" -ErrorAction Continue
    exit 1
}
