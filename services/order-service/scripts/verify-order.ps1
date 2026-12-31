# Creates an offer with stock, then orders it: repeated, cancelled, and paid.
# Needs Catalog, Inventory, Seller, Offer, Cart and Order running with the local profile.
# Leaves its test records behind, closed or archived.
param(
    [string]$OrderUrl = 'http://localhost:18087',
    [string]$CartUrl = 'http://localhost:18086',
    [string]$InventoryUrl = 'http://localhost:18083',
    [string]$OfferUrl = 'http://localhost:18085',
    [string]$SellerUrl = 'http://localhost:18084',
    [string]$CatalogUrl = 'http://localhost:18081'
)
$ErrorActionPreference = 'Stop'
$tenant = '11111111-1111-4111-8111-111111111111'
$script:failed = 0

function Send($method, $url, $body, $etag, $key) {
    $headers = @{ 'X-Tenant-Id' = $tenant }
    if ($etag) { $headers['If-Match'] = $etag }
    if ($key) { $headers['Idempotency-Key'] = $key }
    $request = @{ Uri = $url; Method = $method; Headers = $headers; UseBasicParsing = $true }
    if ($body) { $request.Body = ($body | ConvertTo-Json -Depth 5); $request.ContentType = 'application/json' }
    try {
        $response = Invoke-WebRequest @request
        return @{ Status = [int]$response.StatusCode; Etag = "$($response.Headers['ETag'])"; Body = $(if ([int]$response.StatusCode -ne 204) { $response.Content | ConvertFrom-Json }) }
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
$carts = "$CartUrl/api/v1/carts"
$orders = "$OrderUrl/api/v1/orders"

$set = Need (Send POST "$catalog/attribute-sets" @{ code = $run.Replace('-', '_'); name = $run; definitions = @() }) 'attribute set'
$product = Need (Send POST "$catalog/products" @{ attributeSetId = $set.Body.id; name = $run; slug = $run; attributes = @{} }) 'product'
$products = "$catalog/products/$($product.Body.id)"
$variant = Need (Send POST "$products/variants" @{ sku = $run; name = $run; attributes = @{} }) 'variant'
Need (Send POST "$products/activate") 'activate product' | Out-Null
Need (Send POST "$products/variants/$($variant.Body.id)/activate") 'activate variant' | Out-Null
$seller = Need (Send POST $sellers @{ code = $run; displayName = $run; legalName = $run; countryCode = 'IN'; contactEmail = 'shop@example.com' }) 'seller'
$sellerPath = "$sellers/$($seller.Body.id)"
$seller = Need (Send POST "$sellerPath/submit" $null $seller.Etag) 'submit seller'
$seller = Need (Send POST "$sellerPath/approve" $null $seller.Etag) 'approve seller'
$offer = Need (Send POST $offers @{ sellerId = $seller.Body.id; productId = $product.Body.id; variantId = $variant.Body.id; condition = 'NEW'; price = @{ amount = '499.50'; currency = 'INR' } }) 'offer'
$offerPath = "$offers/$($offer.Body.id)"
$location = Need (Send POST "$InventoryUrl/api/v1/stock-locations" @{ code = $run; name = $run }) 'stock location'
Need (Send POST "$InventoryUrl/api/v1/stock-adjustments" @{ locationId = $location.Body.id; skuId = $offer.Body.id; delta = 5; reason = 'Verification run' } $null $run) 'stock' | Out-Null

$offer = Need (Send POST "$offerPath/publish" $null $offer.Etag) 'publish offer'
$stock = "$InventoryUrl/api/v1/stock-availability/$($offer.Body.id)"
$cart = Need (Send POST $carts @{ currency = 'INR' }) 'cart'
$cartPath = "$carts/$($cart.Body.id)"
Need (Send PUT "$cartPath/items/$($offer.Body.id)" @{ quantity = 2 }) 'cart item' | Out-Null

Check 'Wrong total is refused' (Send POST $orders @{ cartId = $cart.Body.id; expectedItemsTotal = '1.00' }).Status 409
$request = @{ cartId = $cart.Body.id; expectedItemsTotal = '999.00' }
$first = Send POST $orders $request
Check 'Place order' "$($first.Status) $($first.Body.status)" '201 AWAITING_PAYMENT'
$again = Send POST $orders $request
Check 'Repeating returns the same order' "$($again.Status) $($again.Body.id)" "200 $($first.Body.id)"
Check 'Two of five are reserved' (Send GET $stock).Body.available 3
Check 'Cancel' (Send POST "$orders/$($first.Body.id)/cancel").Body.status 'CANCELLED'
Check 'Stock is free again' (Send GET $stock).Body.available 5
$second = Send POST $orders $request
Check 'Order the cart again' "$($second.Status) $($second.Body.status)" '201 AWAITING_PAYMENT'
$path = "$orders/$($second.Body.id)"
Check 'Confirm the payment' (Send POST "$path/confirm" @{ paymentReference = $run }).Body.status 'CONFIRMED'
Check 'Paid order cannot be cancelled' (Send POST "$path/cancel").Status 409
Check 'Show order' (Send GET $path).Body.itemsTotal '999.00'
Check 'Stock was taken' (Send GET $stock).Body.onHand 3
Check 'Cart is gone' (Send GET $cartPath).Status 404

Need (Send POST "$offerPath/archive" $null $offer.Etag) 'archive offer' | Out-Null
Need (Send POST "$sellerPath/close" @{ reason = 'Verification run' } $seller.Etag) 'close seller' | Out-Null
Need (Send POST "$products/archive") 'archive product' | Out-Null
if ($script:failed) { throw "$script:failed checks failed" }
Write-Host 'All checks passed.'
