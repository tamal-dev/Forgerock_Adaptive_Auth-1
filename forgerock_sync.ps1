# forgerock_sync.ps1
if (-not (Get-Command git -ErrorAction SilentlyContinue)) { Write-Error "Git not found. Install Git for Windows: https://git-scm.com/download/win"; exit 1 }
$TempDir = Join-Path $env:TEMP ("forgerock_clone_{0}" -f (Get-Random -Maximum 100000))
New-Item -ItemType Directory -Path $TempDir | Out-Null

$RepoDir = Join-Path $TempDir 'repo'
git clone --depth 1 https://github.com/tamal-dev/Forgerock_Adaptive_Auth-demo $RepoDir

$Src = $RepoDir
$DestRoot = 'E:\G_Drive\Identity_&_Access_Spring_Projects\Forgerock_Adaptive_Auth-demo-2'
$CopyLog = Join-Path $env:TEMP 'forgerock_copy_log.txt'
if (Test-Path $CopyLog) { Remove-Item $CopyLog -Force }

Get-ChildItem -Path $Src -Recurse -File | ForEach-Object {
    $rel = $_.FullName.Substring($Src.Length).TrimStart('\')
    if ($rel -match '^\.git\\' -or $rel -match '^\.git$') { return }
    $dest = Join-Path $DestRoot $rel
    if (-not (Test-Path $dest)) {
        New-Item -ItemType Directory -Path (Split-Path $dest) -Force | Out-Null
        Copy-Item -Path $_.FullName -Destination $dest
        "COPIED: $rel" | Out-File -FilePath $CopyLog -Append
    } else {
        "SKIPPED (exists): $rel" | Out-File -FilePath $CopyLog -Append
    }
}

"CLONE_DIR:$RepoDir" | Out-File -FilePath $CopyLog -Append
"DEST_ROOT:$DestRoot" | Out-File -FilePath $CopyLog -Append
$copied = (Select-String -Path $CopyLog -Pattern '^COPIED:' -SimpleMatch | Measure-Object).Count
$skipped = (Select-String -Path $CopyLog -Pattern '^SKIPPED' -SimpleMatch | Measure-Object).Count
"SUMMARY: COPIED=$copied SKIPPED=$skipped" | Out-File -FilePath $CopyLog -Append

# Show the first 200 lines of the log for quick feedback
Get-Content -Path $CopyLog -TotalCount 200

# Remove the temporary clone (change or comment out this line if you want to inspect the clone folder)
Remove-Item -LiteralPath $TempDir -Recurse -Force
Write-Output "Temp clone removed: $TempDir"
Write-Output "Copy log: $CopyLog"
