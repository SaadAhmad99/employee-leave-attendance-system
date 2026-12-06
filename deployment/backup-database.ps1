param(
    [string]$DatabaseName = "employee_leave_attendance"
)

$ErrorActionPreference = "Stop"

$ProjectRoot = Split-Path -Parent $PSScriptRoot
$BackupDirectory = Join-Path $ProjectRoot "database\backups"

$MySQLBin = if ($env:MYSQL_BIN) {
    $env:MYSQL_BIN
} else {
    "C:\Program Files\MySQL\MySQL Server 26.10\bin"
}

$MySQLDump = Join-Path $MySQLBin "mysqldump.exe"

if (-not $env:DB_USERNAME) {
    throw "DB_USERNAME environment variable is missing."
}

if (-not (Test-Path $MySQLDump)) {
    throw "mysqldump.exe was not found. Check MYSQL_BIN."
}

New-Item -ItemType Directory -Force -Path $BackupDirectory | Out-Null

$Timestamp = Get-Date -Format "yyyy-MM-dd_HH-mm-ss"
$BackupFile = Join-Path $BackupDirectory "elams_backup_$Timestamp.sql"

Write-Host "Starting database backup..." -ForegroundColor Cyan

& $MySQLDump `
    "--user=$env:DB_USERNAME" `
    "--password" `
    "--set-gtid-purged=OFF" `
    "--single-transaction" `
    "--routines" `
    "--triggers" `
    "--result-file=$BackupFile" `
    $DatabaseName

if ($LASTEXITCODE -ne 0) {
    if (Test-Path $BackupFile) {
        Remove-Item $BackupFile -Force
    }
    throw "Database backup failed."
}

if (-not (Test-Path $BackupFile) -or (Get-Item $BackupFile).Length -eq 0) {
    throw "Backup file was not created correctly."
}

Write-Host "Backup completed successfully:" -ForegroundColor Green
Write-Host $BackupFile
