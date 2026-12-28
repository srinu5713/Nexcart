param([string]$BaseUrl = 'http://localhost:18082')
$ErrorActionPreference = 'Stop'
$tenant = [guid]::NewGuid().ToString()
$otherTenant = [guid]::NewGuid().ToString()
$headers = @{ 'X-Tenant-Id'=$tenant; 'Content-Type'='application/json' }
$code = 'PL12A-' + [guid]::NewGuid().ToString('N').Substring(0,16)
function ExpectStatus([string]$Method, [string]$Uri, [hashtable]$Headers, [int]$Expected, [string]$Body = $null) {
    $actual = 0
    try {
        $params = @{ Method=$Method; Uri=$Uri; Headers=$Headers; UseBasicParsing=$true; ErrorAction='Stop' }
        if ($Method -notin @('Get','Head') -and $null -ne $Body) { $params.Body = $Body }
        $res = Invoke-WebRequest @params
        $actual = [int]$res.StatusCode
    } catch {
        if ($_.Exception.Response) { $actual = [int]$_.Exception.Response.StatusCode }
        else { throw }
    }
    if ($actual -ne $Expected) { throw "FAIL $Method $Uri expected $Expected, got $actual" }
    Write-Host "PASS $Method HTTP $actual"
}
$createBody = @{ code=$code; name='Price List Batch 12A'; currency='INR'; priority=100 } | ConvertTo-Json
$list = Invoke-RestMethod "$BaseUrl/api/v1/price-lists" -Method Post -Headers $headers -Body $createBody
if ($list.status -ne 'DRAFT' -or $list.code -ne $code) { throw 'Create returned unexpected data' }
$id = $list.id
$get = Invoke-RestMethod "$BaseUrl/api/v1/price-lists/$id" -Headers $headers
if ($get.id -ne $id) { throw 'Get returned wrong list' }
$page = Invoke-RestMethod "$BaseUrl/api/v1/price-lists?status=DRAFT&page=0&size=20" -Headers $headers
if (@($page.content | Where-Object { $_.id -eq $id }).Count -ne 1) { throw 'List/filter did not include created list' }
$updateBody = @{ name='Price List Batch 12A Updated'; priority=50 } | ConvertTo-Json
$updated = Invoke-RestMethod "$BaseUrl/api/v1/price-lists/$id" -Method Put -Headers $headers -Body $updateBody
if ($updated.name -ne 'Price List Batch 12A Updated' -or $updated.priority -ne 50) { throw 'Draft update failed' }
ExpectStatus 'Post' "$BaseUrl/api/v1/price-lists" $headers 409 $createBody
ExpectStatus 'Get' "$BaseUrl/api/v1/price-lists/$id" @{ 'X-Tenant-Id'=$otherTenant } 404
$active = Invoke-RestMethod "$BaseUrl/api/v1/price-lists/$id/activate" -Method Post -Headers $headers
if ($active.status -ne 'ACTIVE') { throw 'Activate failed' }
ExpectStatus 'Put' "$BaseUrl/api/v1/price-lists/$id" $headers 409 $updateBody
ExpectStatus 'Delete' "$BaseUrl/api/v1/price-lists/$id" $headers 409
$archived = Invoke-RestMethod "$BaseUrl/api/v1/price-lists/$id/archive" -Method Post -Headers $headers
if ($archived.status -ne 'ARCHIVED') { throw 'Archive failed' }
ExpectStatus 'Post' "$BaseUrl/api/v1/price-lists/$id/activate" $headers 409
# Separate DRAFT list to verify deletion without changing the archived record.
$deleteBody = @{ code=('DEL-' + [guid]::NewGuid().ToString('N').Substring(0,16)); name='Delete test'; currency='INR'; priority=100 } | ConvertTo-Json
$deletable = Invoke-RestMethod "$BaseUrl/api/v1/price-lists" -Method Post -Headers $headers -Body $deleteBody
ExpectStatus 'Delete' "$BaseUrl/api/v1/price-lists/$($deletable.id)" $headers 204
ExpectStatus 'Get' "$BaseUrl/api/v1/price-lists/$($deletable.id)" $headers 404
Write-Host 'PASS: Price List CRUD, pagination/filtering, lifecycle and tenant-scoped reads.' -ForegroundColor Green
