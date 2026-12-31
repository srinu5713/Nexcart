$ErrorActionPreference = 'Stop'
if (-not (Test-Path 'pom.xml')) { throw 'Run from services/pricing-service.' }
if (-not (Test-Path '.env')) { throw 'Missing local .env; copy .env.example and set credentials.' }
Get-Content '.env' | ForEach-Object {
    $line = $_.Trim()
    if ($line -and -not $line.StartsWith('#')) {
        $parts = $line -split '=', 2
        if ($parts.Count -eq 2) {
            [Environment]::SetEnvironmentVariable($parts[0].Trim(), $parts[1].Trim().Trim('"'), 'Process')
        }
    }
}
if (-not (Test-Path 'infra/compose.yaml')) { throw 'Expected infra/compose.yaml is missing.' }
docker compose --env-file .env -f infra/compose.yaml up -d
if ($LASTEXITCODE -ne 0) { throw 'Docker Compose startup failed.' }
Write-Host 'Starting Pricing Service in foreground. Inspect Flyway and Hibernate logs.'
& mvn spring-boot:run "-Dspring-boot.run.jvmArguments=-Duser.timezone=UTC" -DskipTests
if ($LASTEXITCODE -ne 0) { throw 'Spring Boot startup failed.' }
