$ErrorActionPreference = 'Stop'
if (-not (Test-Path 'pom.xml')) { throw 'Run from services/pricing-service.' }
$log = Join-Path (Get-Location) 'pricing-build.log'
Write-Host 'Compiling Pricing Service; tests will not execute.'
& mvn clean package -DskipTests 2>&1 | Tee-Object -FilePath $log
if ($LASTEXITCODE -ne 0) { throw "Maven failed. See $log" }
Write-Host 'BUILD SUCCESS. This does not prove startup or API behavior.'
