# Restores a dump into the empty database that DB_URL points to (Neon).
# Connection data comes from monetra-server/.env; the password is never printed or put on a command line.
param(
    # Defaults to the newest file in backups/
    [string]$Dump,
    [string]$EnvFile = (Join-Path $PSScriptRoot '..\..\monetra-server\.env')
)
$ErrorActionPreference = 'Stop'
$image = 'postgres:18-alpine'

if (-not $Dump) {
    $Dump = Get-ChildItem (Join-Path $PSScriptRoot 'backups\*.dump') |
        Sort-Object LastWriteTime | Select-Object -Last 1 -ExpandProperty FullName
}
if (-not $Dump) { throw 'No dump found. Run backup.ps1 first.' }
$Dump = (Resolve-Path $Dump).Path

$settings = @{}
foreach ($line in Get-Content $EnvFile) {
    if ($line -match '^\s*(DB_[A-Z]+)\s*=\s*(.*?)\s*$') { $settings[$Matches[1]] = $Matches[2] }
}
if ($settings.DB_URL -notmatch '^jdbc:postgresql://([^:/?]+)(?::(\d+))?/([^?]+)(?:\?(.*))?$') {
    throw 'DB_URL must look like jdbc:postgresql://HOST/DATABASE?sslmode=require'
}
$dbHost = $Matches[1]
$port = if ($Matches[2]) { $Matches[2] } else { '5432' }
$database = $Matches[3]
$sslMode = if ($Matches[4] -match 'sslmode=([a-z-]+)') { $Matches[1] } else { 'require' }

if ($dbHost -in 'localhost', '127.0.0.1') { throw 'DB_URL still points to the local database. Set the Neon values in .env first.' }
if ($dbHost -match '-pooler\.') { throw 'Use the direct Neon host, without "-pooler".' }

$variables = @{
    PGHOST = $dbHost; PGPORT = $port; PGDATABASE = $database; PGSSLMODE = $sslMode
    PGUSER = $settings.DB_USERNAME; PGPASSWORD = $settings.DB_PASSWORD
}
try {
    foreach ($key in $variables.Keys) { Set-Item "env:$key" $variables[$key] }
    # "-e NAME" without a value passes the variable through from this process
    $common = @('run', '--rm', '-e', 'PGHOST', '-e', 'PGPORT', '-e', 'PGDATABASE', '-e', 'PGSSLMODE', '-e', 'PGUSER', '-e', 'PGPASSWORD')

    $tables = docker @common $image psql -X -A -t -c "select count(*) from pg_tables where schemaname = 'public'"
    if ($LASTEXITCODE -ne 0) { throw 'Cannot connect to the target database' }
    if ([int]$tables -ne 0) { throw "The target database already has $tables tables. Nothing was imported." }

    # One transaction: either everything is imported or nothing.
    # --no-comments: the only comment belongs to the pgcrypto extension, which another role may own
    docker @common -v "${Dump}:/backup.dump:ro" $image pg_restore -d $database --no-owner --no-acl --no-comments --single-transaction --exit-on-error /backup.dump
    if ($LASTEXITCODE -ne 0) { throw 'pg_restore failed. Nothing was imported.' }

    docker @common $image psql -X -c "select (select count(*) from user_data) users, (select count(*) from settlement) settlements, (select count(*) from investment) investments, (select count(*) from instrument_icon) icons, (select count(*) from databasechangelog) liquibase_changesets"
    if ($LASTEXITCODE -ne 0) { throw 'The import finished, but reading the row counts failed' }
    Write-Host "Imported $Dump"
}
finally {
    foreach ($key in $variables.Keys) { Remove-Item "env:$key" -ErrorAction SilentlyContinue }
}
