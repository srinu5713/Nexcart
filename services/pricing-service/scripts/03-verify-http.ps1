$ErrorActionPreference = 'Stop'
$base = 'http://localhost:18082'
$checks = @(
    @{ Name='Actuator health'; Path='/actuator/health' },
    @{ Name='OpenAPI generated'; Path='/v3/api-docs' },
    @{ Name='Swagger configuration'; Path='/v3/api-docs/swagger-config' },
    @{ Name='Price Lists YAML'; Path='/openapi/price-lists.yaml' },
    @{ Name='Price List Entries YAML'; Path='/openapi/price-list-entries.yaml' },
    @{ Name='Price Resolution YAML'; Path='/openapi/price-resolution.yaml' }
)
$failed = $false
foreach ($check in $checks) {
    try {
        $response = Invoke-WebRequest -Uri ($base + $check.Path) -UseBasicParsing -TimeoutSec 10
        Write-Host ('PASS {0}: HTTP {1}' -f $check.Name, [int]$response.StatusCode)
    } catch {
        Write-Host ('FAIL {0}: {1}' -f $check.Name, $_.Exception.Message)
        $failed = $true
    }
}
if ($failed) { throw 'One or more HTTP checks failed.' }
$config = Invoke-RestMethod "$base/v3/api-docs/swagger-config"
$urls = @($config.urls | ForEach-Object { $_.url })
foreach ($expected in @('/openapi/price-lists.yaml','/openapi/price-list-entries.yaml','/openapi/price-resolution.yaml')) {
    if ($expected -notin $urls) { throw "Swagger dropdown missing $expected" }
}
$docs = Invoke-RestMethod "$base/v3/api-docs"
$paths = @($docs.paths.PSObject.Properties.Name)
foreach ($expected in @('/api/v1/price-lists','/api/v1/price-lists/{priceListId}','/api/v1/prices/resolve','/api/v1/prices/resolve/bulk')) {
    if ($expected -notin $paths) { throw "Generated OpenAPI is missing $expected" }
}
Write-Host 'PASS Swagger dropdown and representative generated endpoint paths.'
Write-Host 'NOTE: This does not prove CRUD or price resolution behavior.'
