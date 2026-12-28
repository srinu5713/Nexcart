param([string]$BaseUrl = 'http://localhost:18082')
$ErrorActionPreference='Stop'
$tenant=[guid]::NewGuid().ToString()
$headers=@{'X-Tenant-Id'=$tenant;'Content-Type'='application/json'}
$code='RESOLVE-' + [guid]::NewGuid().ToString('N').Substring(0,16)
$product=[guid]::NewGuid().ToString()
$list=Invoke-RestMethod "$BaseUrl/api/v1/price-lists" -Method Post -Headers $headers -Body (@{code=$code;name='Resolution smoke';currency='INR';priority=100}|ConvertTo-Json)
$id=$list.id
$entry=Invoke-RestMethod "$BaseUrl/api/v1/price-lists/$id/entries" -Method Post -Headers $headers -Body (@{productId=$product;amount='350.00'}|ConvertTo-Json)
$active=Invoke-RestMethod "$BaseUrl/api/v1/price-lists/$id/activate" -Method Post -Headers $headers
if ($active.status -ne 'ACTIVE') { throw 'Activation did not produce ACTIVE' }
$resolved=Invoke-RestMethod "$BaseUrl/api/v1/prices/resolve" -Method Post -Headers $headers -Body (@{productId=$product;currency='INR'}|ConvertTo-Json)
if ([decimal]$resolved.amount -ne [decimal]'350.00' -or $resolved.priceListId -ne $id) { throw 'Resolution returned unexpected price/list' }
$archived=Invoke-RestMethod "$BaseUrl/api/v1/price-lists/$id/archive" -Method Post -Headers $headers
if ($archived.status -ne 'ARCHIVED') { throw 'Archive did not produce ARCHIVED' }
try {
    Invoke-RestMethod "$BaseUrl/api/v1/prices/resolve" -Method Post -Headers $headers -Body (@{productId=$product;currency='INR'}|ConvertTo-Json) | Out-Null
    throw 'Expected 404 after archive'
} catch {
    if (-not $_.Exception.Response -or [int]$_.Exception.Response.StatusCode -ne 404) { throw }
}
Write-Host "PASS: DRAFT -> ACTIVE -> ARCHIVED and price resolution for $id" -ForegroundColor Green
