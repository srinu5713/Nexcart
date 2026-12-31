$ErrorActionPreference = "Stop"

$projectRoot = $PSScriptRoot

Set-Location $projectRoot

$envFile = Join-Path $projectRoot ".env"

if (-not (Test-Path $envFile)) {
    throw ".env file not found."
}

Write-Host "Loading Nexcart Catalog environment..." -ForegroundColor Cyan

Get-Content $envFile | ForEach-Object {

    $line = $_.Trim()

    if ($line -and !$line.StartsWith("#")) {

        $parts = $line -split "=", 2

        if ($parts.Count -eq 2) {

            $key = $parts[0].Trim()
            $value = $parts[1].Trim()

            [Environment]::SetEnvironmentVariable(
                    $key,
                    $value,
                    "Process"
            )
        }
    }
}

$requiredVariables = @(
    "CATALOG_DB_HOST",
    "CATALOG_DB_PORT",
    "CATALOG_DB_NAME",
    "CATALOG_DB_USERNAME",
    "CATALOG_DB_PASSWORD"
)

foreach ($key in $requiredVariables) {

    $value = [Environment]::GetEnvironmentVariable($key)

    if ([string]::IsNullOrWhiteSpace($value)) {
        throw "Required environment variable missing: $key"
    }
}

Write-Host "Environment loaded successfully." -ForegroundColor Green

Write-Host "Starting Nexcart Catalog Service..." -ForegroundColor Cyan

mvn spring-boot:run "-Dspring-boot.run.profiles=local" "-Dspring-boot.run.jvmArguments=-Duser.timezone=UTC" -DskipTests

if ($LASTEXITCODE -ne 0) {
    throw "Catalog Service startup command failed."
}