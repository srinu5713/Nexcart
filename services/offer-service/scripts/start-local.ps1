# Starts the database and the service. Run from services/offer-service.
$ErrorActionPreference = 'Stop'
if (-not (Test-Path 'pom.xml')) { throw 'Run from services/offer-service.' }
if (-not (Test-Path '.env')) { throw 'Missing .env: copy .env.example to .env and set OFFER_DB_PASSWORD.' }
Get-Content '.env' | ForEach-Object {
    $line = $_.Trim()
    if ($line -and -not $line.StartsWith('#')) {
        $parts = $line -split '=', 2
        if ($parts.Count -eq 2) {
            [Environment]::SetEnvironmentVariable($parts[0].Trim(), $parts[1].Trim(), 'Process')
        }
    }
}
if (-not $env:OFFER_DB_PASSWORD) { throw 'OFFER_DB_PASSWORD is empty in .env.' }
docker compose --env-file .env -f infra/compose.yaml up -d --wait
if ($LASTEXITCODE -ne 0) { throw 'The database did not start.' }
mvn spring-boot:run "-Dspring-boot.run.profiles=local" -DskipTests
if ($LASTEXITCODE -ne 0) { throw 'The service did not start.' }
