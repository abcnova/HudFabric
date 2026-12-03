$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem

$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$artifactRoot = Join-Path $repoRoot 'artifacts'
$snapshotRoot = Join-Path $artifactRoot '1.1.0-SNAPSHOT'
$excludedSegments = @('.git', '.gradle', 'build', 'run', 'logs', 'config', 'history', 'verification', 'out')
$rootFiles = @('.gitignore', 'README.md', 'CHANGELOG.md', 'LICENSE', 'THIRD_PARTY_NOTICES.md')
$publishingFiles = @(
    'publishing/summary.txt',
    'publishing/modrinth-description.md',
    'publishing/curseforge-description.html',
    'publishing/upload-field-map.md',
    'publishing/jar-matrix-1.1.0-SNAPSHOT.md',
    'publishing/release-notes-1.1.0-SNAPSHOT.md'
)

function New-SnapshotBundle([string] $fileName, [bool] $includeJars) {
    $target = Join-Path $artifactRoot $fileName
    if (Test-Path -LiteralPath $target) {
        $stamp = Get-Date -Format 'yyyy-MM-dd-HHmmss'
        $quarantine = Join-Path (Split-Path $repoRoot -Parent) "outputs\release-quarantine\$stamp\replaced-bundles"
        New-Item -ItemType Directory -Path $quarantine -Force | Out-Null
        $backup = Join-Path $quarantine "previous-$fileName"
        if (Test-Path -LiteralPath $backup) { throw "Snapshot bundle backup already exists: $backup" }
        Move-Item -LiteralPath $target -Destination $backup
    }

    $stream = [IO.File]::Open($target, [IO.FileMode]::CreateNew, [IO.FileAccess]::ReadWrite, [IO.FileShare]::None)
    $archive = [IO.Compression.ZipArchive]::new($stream, [IO.Compression.ZipArchiveMode]::Create, $false, [Text.UTF8Encoding]::new($false))
    try {
        $paths = [Collections.Generic.List[string]]::new()
        foreach ($relative in ($rootFiles + $publishingFiles)) {
            $paths.Add((Join-Path $repoRoot $relative))
        }
        foreach ($file in Get-ChildItem (Join-Path $repoRoot 'versions') -Recurse -File) {
            $relative = [IO.Path]::GetRelativePath($repoRoot, $file.FullName)
            $segments = $relative -split '[\\/]'
            if ($segments | Where-Object { $_ -in $excludedSegments }) { continue }
            if ($file.Extension -in @('.log', '.tmp', '.bak')) { continue }
            $paths.Add($file.FullName)
        }
        if ($includeJars) {
            foreach ($file in Get-ChildItem $snapshotRoot -File) { $paths.Add($file.FullName) }
        }

        foreach ($path in ($paths | Sort-Object -Unique)) {
            if (-not (Test-Path -LiteralPath $path -PathType Leaf)) { throw "Bundle input missing: $path" }
            $relative = [IO.Path]::GetRelativePath($repoRoot, $path) -replace '\\', '/'
            [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($archive, $path, "HudFabric/$relative", [IO.Compression.CompressionLevel]::Optimal) | Out-Null
        }
        $entry = $archive.CreateEntry('HudFabric/BUNDLE-README.txt')
        $writer = [IO.StreamWriter]::new($entry.Open(), [Text.UTF8Encoding]::new($false))
        try {
            $writer.WriteLine('HudFabric 1.1.0-SNAPSHOT Beta')
            $writer.WriteLine('Pre-release build for testing; not the stable 1.1.0 release.')
            $writer.WriteLine('See README.md and CHANGELOG.md. Use only the JAR matching your Minecraft version.')
        } finally { $writer.Dispose() }
    } finally {
        $archive.Dispose()
    }
    Write-Output "Created $fileName ($((Get-Item $target).Length) bytes)"
}

New-SnapshotBundle 'HudFabric-1.1.0-SNAPSHOT-source.zip' $false
New-SnapshotBundle 'HudFabric-full-project-1.1.0-SNAPSHOT.zip' $true
