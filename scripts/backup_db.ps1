# Automated Database Backup Script (Production Practice #28)
# Usage: .\scripts\backup_db.ps1
param(
    [string]$DbHost = "127.0.0.1",
    [int]$DbPort = 3306,
    [string]$DbName = "bank_management_system",
    [string]$DbUser = "root",
    [string]$OutDir = "D:\BankManagementSystem\backups",
    [string]$DumpExe = "mariadb-dump.exe"
)

New-Item -ItemType Directory -Force -Path $OutDir | Out-Null
$stamp = Get-Date -Format "yyyyMMdd_HHmmss"
$outFile = Join-Path $OutDir "${DbName}_${stamp}.sql"

& $DumpExe -h $DbHost -P $DbPort -u $DbUser --single-transaction --routines --triggers $DbName > $outFile
if ($LASTEXITCODE -ne 0) {
    throw "Backup failed with exit code $LASTEXITCODE"
}
$sizeKB = [math]::Round((Get-Item $outFile).Length / 1KB, 2)
Write-Host "Backup complete: $outFile ($sizeKB KB)"
