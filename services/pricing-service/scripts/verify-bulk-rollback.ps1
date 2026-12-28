param([string]$BaseUrl = 'http://localhost:18082')
$ErrorActionPreference = 'Stop'
$tenant = [guid]::NewGuid().ToString()
$headers = @{ 'X-Tenant-Id'=$tenant; 'Content-Type'='application/json' }
$code = 'ROLLBACK-' + [guid]::NewGuid().ToString('N').Substring(0,16)
$listBody = @{ code=$code; name='Rollback verification'; currency='INR'; priority=100 } | ConvertTo-Json
$list = Invoke-RestMethod "$BaseUrl/api/v1/price-lists" -Method Post -Headers $headers -Body $listBody
$id = $list.id
$product = [guid]::NewGuid().ToString()
$initial = @{ items=@(@{ productId=$product; amount='100.00' }) } | ConvertTo-Json -Depth 8
$created = Invoke-RestMethod "$BaseUrl/api/v1/price-lists/$id/entries/bulk" -Method Post -Headers $headers -Body $initial
$entryId = $created.items[0].id
$bad = @{ items=@(
    @{ entryId=$entryId; amount='150.00' },
    @{ entryId=[guid]::NewGuid().ToString(); amount='200.00' }
) } | ConvertTo-Json -Depth 8
try {
    Invoke-RestMethod "$BaseUrl/api/v1/price-lists/$id/entries/bulk" -Method Put -Headers $headers -Body $bad | Out-Null
    throw 'FAIL: expected missing entry to reject bulk update'
} catch {
    if (-not $_.Exception.Response -or [int]$_.Exception.Response.StatusCode -ne 404) { throw }
}
$after = Invoke-RestMethod "$BaseUrl/api/v1/price-lists/$id/entries/$entryId" -Method Get -Headers $headers
if ([decimal]$after.amount -ne [decimal]'100.00') { throw "FAIL: bulk update was not atomic, amount is $($after.amount)" }
Write-Host 'PASS: failed bulk update left existing amount unchanged.' -ForegroundColor Green
