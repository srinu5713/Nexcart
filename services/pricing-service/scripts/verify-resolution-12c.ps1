param([string]$BaseUrl = 'http://localhost:18082')
$ErrorActionPreference='Stop'
$tenant=[guid]::NewGuid().ToString()
$headers=@{'X-Tenant-Id'=$tenant;'Content-Type'='application/json'}
$product=[guid]::NewGuid().ToString()
$variant=[guid]::NewGuid().ToString()
$missing=[guid]::NewGuid().ToString()
$code='R12C-' + [guid]::NewGuid().ToString('N').Substring(0,16)
$list=Invoke-RestMethod "$BaseUrl/api/v1/price-lists" -Method Post -Headers $headers -Body (@{code=$code;name='Resolution test';currency='INR';priority=100}|ConvertTo-Json)
$id=$list.id
$items=@{items=@(@{productId=$product;amount='300.00'},@{productId=$product;variantId=$variant;amount='250.00'})}|ConvertTo-Json -Depth 8
$created=Invoke-RestMethod "$BaseUrl/api/v1/price-lists/$id/entries/bulk" -Method Post -Headers $headers -Body $items
if (@($created.items).Count -ne 2) { throw 'Bulk entry creation failed' }
$active=Invoke-RestMethod "$BaseUrl/api/v1/price-lists/$id/activate" -Method Post -Headers $headers
if ($active.status -ne 'ACTIVE') { throw 'Activation failed' }
$generic=Invoke-RestMethod "$BaseUrl/api/v1/prices/resolve" -Method Post -Headers $headers -Body (@{productId=$product;currency='INR'}|ConvertTo-Json)
if ([decimal]$generic.amount -ne 300) { throw 'Product price mismatch' }
$specific=Invoke-RestMethod "$BaseUrl/api/v1/prices/resolve" -Method Post -Headers $headers -Body (@{productId=$product;variantId=$variant;currency='INR'}|ConvertTo-Json)
if ([decimal]$specific.amount -ne 250) { throw 'Variant precedence mismatch' }
$bulkBody=@{items=@(@{productId=$product;currency='INR'},@{productId=$product;variantId=$variant;currency='INR'},@{productId=$missing;currency='INR'})}|ConvertTo-Json -Depth 8
$bulk=Invoke-RestMethod "$BaseUrl/api/v1/prices/resolve/bulk" -Method Post -Headers $headers -Body $bulkBody
if (@($bulk.results).Count -ne 3) { throw 'Bulk resolution count mismatch' }
if ($bulk.results[0].status -ne 'RESOLVED' -or $bulk.results[1].status -ne 'RESOLVED' -or $bulk.results[2].status -ne 'NOT_FOUND') { throw 'Bulk resolution statuses mismatch' }
Write-Host 'PASS: product, variant precedence, and bulk resolution' -ForegroundColor Green
