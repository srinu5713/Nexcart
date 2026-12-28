param([string]$BaseUrl = 'http://localhost:18082')
$ErrorActionPreference='Stop'
$tenant=[guid]::NewGuid().ToString()
$headers=@{'X-Tenant-Id'=$tenant;'Content-Type'='application/json'}
$code='BULK-' + [guid]::NewGuid().ToString('N').Substring(0,16)
$list=Invoke-RestMethod "$BaseUrl/api/v1/price-lists" -Method Post -Headers $headers -Body (@{code=$code;name='Bulk success';currency='INR';priority=100}|ConvertTo-Json)
$id=$list.id
$products=@([guid]::NewGuid().ToString(),[guid]::NewGuid().ToString())
$create=@{items=@(@{productId=$products[0];amount='1299.00'},@{productId=$products[1];amount='2499.50'})}|ConvertTo-Json -Depth 8
$result=Invoke-RestMethod "$BaseUrl/api/v1/price-lists/$id/entries/bulk" -Method Post -Headers $headers -Body $create
if (@($result.items).Count -ne 2) { throw 'Bulk create returned wrong count' }
$ids=@($result.items[0].id,$result.items[1].id)
if (-not $ids[0] -or -not $ids[1]) { throw 'Missing created entry ID' }
$update=@{items=@(@{entryId=$ids[0];amount='1199.00'},@{entryId=$ids[1];amount='2299.50'})}|ConvertTo-Json -Depth 8
$updated=Invoke-RestMethod "$BaseUrl/api/v1/price-lists/$id/entries/bulk" -Method Put -Headers $headers -Body $update
if (@($updated.items).Count -ne 2) { throw 'Bulk update returned wrong count' }
$a=Invoke-RestMethod "$BaseUrl/api/v1/price-lists/$id/entries/$($ids[0])" -Headers $headers
$b=Invoke-RestMethod "$BaseUrl/api/v1/price-lists/$id/entries/$($ids[1])" -Headers $headers
if ([decimal]$a.amount -ne [decimal]'1199.00' -or [decimal]$b.amount -ne [decimal]'2299.50') { throw 'Updated prices not persisted' }
Write-Host "PASS: bulk create/update persisted for list $id" -ForegroundColor Green
