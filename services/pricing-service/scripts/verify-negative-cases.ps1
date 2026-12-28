param([string]$BaseUrl = 'http://localhost:18082')
$ErrorActionPreference = 'Stop'
$tenant = [guid]::NewGuid().ToString()
$otherTenant = [guid]::NewGuid().ToString()
$headers = @{ 'X-Tenant-Id'=$tenant; 'Content-Type'='application/json' }
function ExpectStatus([string]$method,[string]$uri,[hashtable]$h,[string]$body,[int]$expected) {
    $status = 0
    try {
        $params = @{ Uri=$uri; Method=$method; Headers=$h; UseBasicParsing=$true; ErrorAction='Stop' }
        if ($method -notin @('Get','Head') -and -not [string]::IsNullOrEmpty($body)) { $params.Body=$body }
        $response = Invoke-WebRequest @params
        $status = [int]$response.StatusCode
    } catch {
        if ($_.Exception.Response) { $status=[int]$_.Exception.Response.StatusCode } else { throw }
    }
    if ($status -ne $expected) { throw "FAIL: $method $uri expected $expected, got $status" }
    Write-Host "PASS $method HTTP $status"
}
$code = 'NEG-' + [guid]::NewGuid().ToString('N').Substring(0,16)
$body = @{code=$code;name='Negative API checks';currency='INR';priority=100} | ConvertTo-Json
$list = Invoke-RestMethod "$BaseUrl/api/v1/price-lists" -Method Post -Headers $headers -Body $body
$id = $list.id
ExpectStatus 'Post' "$BaseUrl/api/v1/price-lists" $headers $body 409
ExpectStatus 'Get' "$BaseUrl/api/v1/price-lists/$id" @{'X-Tenant-Id'=$otherTenant} $null 404
ExpectStatus 'Post' "$BaseUrl/api/v1/price-lists/$id/entries/bulk" $headers '{"items":[]}' 400
$product = [guid]::NewGuid().ToString()
$first = @{items=@(@{productId=$product;amount='100.00';validFrom='2027-01-01T00:00:00Z';validTo='2027-02-01T00:00:00Z'})} | ConvertTo-Json -Depth 8
ExpectStatus 'Post' "$BaseUrl/api/v1/price-lists/$id/entries/bulk" $headers $first 201
$overlap = @{items=@(@{productId=$product;amount='200.00';validFrom='2027-01-15T00:00:00Z';validTo='2027-02-15T00:00:00Z'})} | ConvertTo-Json -Depth 8
ExpectStatus 'Post' "$BaseUrl/api/v1/price-lists/$id/entries/bulk" $headers $overlap 409
Write-Host 'PASS: all negative-case smoke checks.' -ForegroundColor Green
