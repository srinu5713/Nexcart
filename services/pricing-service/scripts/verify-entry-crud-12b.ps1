param([string]$BaseUrl = 'http://localhost:18082')
$ErrorActionPreference = 'Stop'
$tenant = [guid]::NewGuid().ToString()
$headers = @{ 'X-Tenant-Id'=$tenant; 'Content-Type'='application/json' }
$code = 'E12B-' + [guid]::NewGuid().ToString('N').Substring(0,16)
$list = Invoke-RestMethod "$BaseUrl/api/v1/price-lists" -Method Post -Headers $headers -Body (@{code=$code;name='Entry CRUD test';currency='INR';priority=100}|ConvertTo-Json)
$id=$list.id
$product=[guid]::NewGuid().ToString()
$entry=Invoke-RestMethod "$BaseUrl/api/v1/price-lists/$id/entries" -Method Post -Headers $headers -Body (@{productId=$product;amount='100.00'}|ConvertTo-Json)
$entryId=$entry.id
if (-not $entryId) { throw 'Missing created entry ID' }
$get=Invoke-RestMethod "$BaseUrl/api/v1/price-lists/$id/entries/$entryId" -Headers $headers
if ([decimal]$get.amount -ne 100) { throw 'Entry GET mismatch' }
$page=Invoke-RestMethod "$BaseUrl/api/v1/price-lists/$id/entries?productId=$product&page=0&size=20" -Headers $headers
if (@($page.content | Where-Object { $_.id -eq $entryId }).Count -ne 1) { throw 'Entry list/filter mismatch' }
$updated=Invoke-RestMethod "$BaseUrl/api/v1/price-lists/$id/entries/$entryId" -Method Put -Headers $headers -Body (@{amount='125.00'}|ConvertTo-Json)
if ([decimal]$updated.amount -ne 125) { throw 'Entry update mismatch' }
$after=Invoke-RestMethod "$BaseUrl/api/v1/price-lists/$id/entries/$entryId" -Headers $headers
if ([decimal]$after.amount -ne 125) { throw 'Entry update not persisted' }
Invoke-RestMethod "$BaseUrl/api/v1/price-lists/$id/entries/$entryId" -Method Delete -Headers $headers | Out-Null
try {
    Invoke-RestMethod "$BaseUrl/api/v1/price-lists/$id/entries/$entryId" -Headers $headers | Out-Null
    throw 'Expected 404 after deletion'
} catch {
    if (-not $_.Exception.Response -or [int]$_.Exception.Response.StatusCode -ne 404) { throw }
}
Write-Host 'PASS: entry create/get/list/update/delete and persistence' -ForegroundColor Green
