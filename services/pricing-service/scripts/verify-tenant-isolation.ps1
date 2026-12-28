param([string]$BaseUrl = 'http://localhost:18082')
$ErrorActionPreference = 'Stop'
$tenant = [guid]::NewGuid().ToString()
$other = [guid]::NewGuid().ToString()
$headers = @{ 'X-Tenant-Id'=$tenant; 'Content-Type'='application/json' }
$body = @{ code=('TENANT-' + [guid]::NewGuid().ToString('N').Substring(0,16)); name='Isolation check'; currency='INR'; priority=100 } | ConvertTo-Json
$list = Invoke-RestMethod "$BaseUrl/api/v1/price-lists" -Method Post -Headers $headers -Body $body
try {
    Invoke-RestMethod "$BaseUrl/api/v1/price-lists/$($list.id)" -Method Get -Headers @{ 'X-Tenant-Id'=$other } | Out-Null
    throw 'FAIL: cross-tenant read unexpectedly succeeded'
} catch {
    if (-not $_.Exception.Response -or [int]$_.Exception.Response.StatusCode -ne 404) { throw }
}
Write-Host 'PASS: cross-tenant Price List read returned 404.' -ForegroundColor Green
