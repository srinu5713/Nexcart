# Walks one new seller through onboarding against a running service. Leaves that seller CLOSED.
param([string]$BaseUrl = 'http://localhost:18084')
$ErrorActionPreference = 'Stop'
$tenant = '11111111-1111-4111-8111-111111111111'
$script:failed = 0

function Send($method, $path, $body, $etag) {
    $headers = @{ 'X-Tenant-Id' = $tenant }
    if ($etag) { $headers['If-Match'] = $etag }
    $request = @{ Uri = "$BaseUrl/api/v1/sellers$path"; Method = $method; Headers = $headers; UseBasicParsing = $true }
    if ($body) { $request.Body = ($body | ConvertTo-Json); $request.ContentType = 'application/json' }
    try {
        $response = Invoke-WebRequest @request
        return @{ Status = [int]$response.StatusCode; Etag = "$($response.Headers['ETag'])"; Body = ($response.Content | ConvertFrom-Json) }
    } catch {
        if (-not $_.Exception.Response) { throw }
        return @{ Status = [int]$_.Exception.Response.StatusCode }
    }
}
function Check($name, $actual, $expected) {
    if ("$actual" -eq "$expected") { Write-Host "PASS $name" }
    else { $script:failed++; Write-Host "FAIL ${name}: expected $expected, got $actual" -ForegroundColor Red }
}

$code = 'verify-' + [guid]::NewGuid().ToString('N').Substring(0, 12)
$draft = Send POST '' @{ code = $code; displayName = 'Verify Shop' }
Check 'Create draft' $draft.Status 201
$path = "/$($draft.Body.id)"
Check 'Incomplete seller cannot be submitted' (Send POST "$path/submit" $null $draft.Etag).Status 422
$details = @{ legalName = 'Verify Shop Ltd'; countryCode = 'IN'; contactEmail = 'shop@example.com' }
Check 'Change without If-Match is refused' (Send PATCH $path $details).Status 428
$ready = Send PATCH $path $details $draft.Etag
Check 'Complete the details' $ready.Status 200
Check 'Change with an old version is refused' (Send PATCH $path $details $draft.Etag).Status 412
$submitted = Send POST "$path/submit" $null $ready.Etag
Check 'Submit' $submitted.Body.status 'SUBMITTED'
$active = Send POST "$path/approve" $null $submitted.Etag
Check 'Approve' $active.Body.status 'ACTIVE'
Check 'Legal name is locked' (Send PATCH $path @{ legalName = 'Other Ltd' } $active.Etag).Status 409
$suspended = Send POST "$path/suspend" @{ reason = 'Verification run' } $active.Etag
Check 'Suspend' $suspended.Body.status 'SUSPENDED'
$closed = Send POST "$path/close" @{ reason = 'Verification run' } $suspended.Etag
Check 'Close' $closed.Body.status 'CLOSED'
$history = Send GET "$path/status-history"
Check 'History' (($history.Body.items | ForEach-Object { $_.toStatus }) -join ' ') 'DRAFT SUBMITTED ACTIVE SUSPENDED CLOSED'
if ($script:failed) { throw "$script:failed checks failed" }
Write-Host 'All checks passed.'
