$ErrorActionPreference = 'Stop'
$files = @(Get-ChildItem 'target/generated-sources/openapi/price-list-bulk' -Recurse -Filter '*Api.java' -ErrorAction Stop)
if ($files.Count -eq 0) { throw 'No generated bulk API interface. Check Maven generation log.' }
$lines = foreach ($file in $files) {
    "===== $($file.FullName) ====="
    Get-Content $file.FullName
}
$lines | Set-Content -Encoding utf8 'bulk-generated-api-full.txt'
Write-Host 'Created bulk-generated-api-full.txt'
