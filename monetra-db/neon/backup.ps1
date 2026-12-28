# Dumps the local monetra-db container to backups/. The local database is only read.
$ErrorActionPreference = 'Stop'

$name = "monetra_db-$(Get-Date -Format 'yyyy-MM-dd-HHmm').dump"
$target = Join-Path $PSScriptRoot "backups\$name"

docker exec monetra-db sh -c "pg_dump -U `$POSTGRES_USER -d `$POSTGRES_DB --format=custom --no-owner --no-acl --file=/tmp/$name"
if ($LASTEXITCODE -ne 0) { throw 'pg_dump failed. Is the monetra-db container running?' }

docker cp "monetra-db:/tmp/$name" $target
$copied = $LASTEXITCODE -eq 0
docker exec monetra-db rm -f "/tmp/$name"
if (-not $copied) { throw 'Copying the dump out of the container failed' }

Write-Host "Saved $target"
