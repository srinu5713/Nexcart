# Creates an active seller and variant, then walks one offer through its lifecycle.
# Needs Catalog, Seller and Offer running with the local profile. Leaves its test records behind, closed or archived.
param(
    [string]$OfferUrl = 'http://localhost:18085',
    [string]$SellerUrl = 'http://localhost:18084',
    [string]$CatalogUrl = 'http://localhost:18081'
)
$ErrorActionPreference = 'Stop'
$tenant = '11111111-1111-4111-8111-111111111111'
$script:failed = 0

function Send($method, $url, $body, $etag) {
    $headers = @{ 'X-Tenant-Id' = $tenant }
    if ($etag) { $headers['If-Match'] = $etag }
    $request = @{ Uri = $url; Method = $method; Headers = $headers; UseBasicParsing = $true }
    if ($body) { $request.Body = ($body | ConvertTo-Json -Depth 5); $request.ContentType = 'application/json' }
    try {
        $response = Invoke-WebRequest @request
        return @{ Status = [int]$response.StatusCode; Etag = "$($response.Headers['ETag'])"; Body = ($response.Content | ConvertFrom-Json) }
    } catch {
        if (-not $_.Exception.Response) { throw }
        return @{ Status = [int]$_.Exception.Response.StatusCode }
    }
}
function Need($result, $what) {
    if ($result.Status -ge 300) { throw "Setup failed: $what returned HTTP $($result.Status)" }
    return $result
}
function Check($name, $actual, $expected) {
    if ("$actual" -eq "$expected") { Write-Host "PASS $name" }
    else { $script:failed++; Write-Host "FAIL ${name}: expected $expected, got $actual" -ForegroundColor Red }
}

$run = 'verify-' + [guid]::NewGuid().ToString('N').Substring(0, 12)
$catalog = "$CatalogUrl/api/v1/catalog"
$sellers = "$SellerUrl/api/v1/sellers"
$offers = "$OfferUrl/api/v1/offers"

$set = Need (Send POST "$catalog/attribute-sets" @{ code = $run.Replace("-", "_"); name = $run; definitions = @() }) 'attribute set'
$product = Need (Send POST "$catalog/products" @{ attributeSetId = $set.Body.id; name = $run; slug = $run; attributes = @{} }) 'product'
$products = "$catalog/products/$($product.Body.id)"
$variant = Need (Send POST "$products/variants" @{ sku = $run; name = $run; attributes = @{} }) 'variant'
$seller = Need (Send POST $sellers @{ code = $run; displayName = $run; legalName = $run; countryCode = 'IN'; contactEmail = 'shop@example.com' }) 'seller'
$sellerPath = "$sellers/$($seller.Body.id)"
$draft = @{ sellerId = $seller.Body.id; productId = $product.Body.id; variantId = $variant.Body.id; condition = 'NEW'; price = @{ amount = '499.50'; currency = 'INR' } }

Check 'A seller that is not approved cannot offer' (Send POST $offers $draft).Status 422
$seller = Need (Send POST "$sellerPath/submit" $null $seller.Etag) 'submit seller'
$seller = Need (Send POST "$sellerPath/approve" $null $seller.Etag) 'approve seller'
$offer = Send POST $offers $draft
Check 'Create draft offer' $offer.Status 201
$path = "$offers/$($offer.Body.id)"
Check 'Second open offer is refused' (Send POST $offers $draft).Status 409
Check 'Inactive variant cannot be published' (Send POST "$path/publish" $null $offer.Etag).Status 422
Need (Send POST "$products/activate") 'activate product' | Out-Null
Need (Send POST "$products/variants/$($variant.Body.id)/activate") 'activate variant' | Out-Null
$old = $offer.Etag
$offer = Send POST "$path/publish" $null $offer.Etag
Check 'Publish' $offer.Body.status 'PUBLISHED'
Check 'Change with an old version is refused' (Send PATCH $path @{ sellerSku = 'A1' } $old).Status 412
$offer = Send PATCH $path @{ price = @{ amount = '450'; currency = 'INR' } } $offer.Etag
Check 'Change the price' $offer.Body.price.amount '450.00'
$offer = Send POST "$path/pause" $null $offer.Etag
Check 'Pause' $offer.Body.status 'PAUSED'
$seller = Need (Send POST "$sellerPath/suspend" @{ reason = 'Verification run' } $seller.Etag) 'suspend seller'
Check 'Suspended seller cannot publish' (Send POST "$path/publish" $null $offer.Etag).Status 422
$offer = Send POST "$path/archive" $null $offer.Etag
Check 'Archive' $offer.Body.status 'ARCHIVED'
Need (Send POST "$sellerPath/close" @{ reason = 'Verification run' } $seller.Etag) 'close seller' | Out-Null
Need (Send POST "$products/archive") 'archive product' | Out-Null
if ($script:failed) { throw "$script:failed checks failed" }
Write-Host 'All checks passed.'
