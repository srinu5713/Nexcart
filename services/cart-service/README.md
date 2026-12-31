# Nexcart Cart Service

A cart holds marketplace offers and quantities, in one currency. Each time it is shown, Cart asks Offer, Seller, Catalog and Inventory for the current state. It reserves no stock.

## Operations

| Request | Effect |
|---|---|
| `POST /api/v1/carts` | Create an empty cart |
| `GET /api/v1/carts/{cartId}` | Show it with current prices and problems |
| `PUT /api/v1/carts/{cartId}/items/{offerId}` | Set the total quantity (1 to 99) and accept the current price |
| `DELETE /api/v1/carts/{cartId}/items/{offerId}` | Remove an item |
| `DELETE /api/v1/carts/{cartId}` | Delete the cart |

A cart holds at most 30 different offers. Carts nobody changed for 30 days are deleted.

## Item problems

| Issue | Meaning | What the shopper can do |
|---|---|---|
| `NOT_FOR_SALE` | The offer, seller, product or variant is not active, or the currency changed | Remove the item |
| `PRICE_CHANGED` | The price differs from `priceWhenAdded` | Set the item again to accept it |
| `INSUFFICIENT_STOCK` | Only `availableQuantity` can be bought | Lower the quantity |
| `UNVERIFIED` | A service gave no answer | Try again shortly |

`readyForCheckout` is true when the cart has items and none has an issue. Order must still check everything again.

## Errors
- 404: no such cart in this tenant.
- 422: the offer is not for sale, uses another currency, or the cart is full.
- 503: Offer gave no answer while an item was being set. Nothing changed; try again.

## Stock
Inventory's `skuId` must be the offer ID. An offer without a stock record counts as sold out.

## Run locally (PowerShell, from this folder)
Start Catalog, Inventory, Seller and Offer first (ports 18081, 18083, 18084 and 18085).

```powershell
Copy-Item .env.example .env
notepad .env          # set CART_DB_PASSWORD; never commit this file
.\scripts\start-local.ps1
```

In a second window:

```powershell
.\scripts\verify-cart.ps1
```

Swagger UI: http://localhost:18086/swagger-ui.html

## Rules
- The contract is `api/openapi/cart-api.yaml`. Change it first; never edit the generated Java.
- Never edit an applied migration; add a new version.

## Security
The `local` profile needs no login and accepts connections from this computer only. Every other profile requires a login. Cart sends no credentials to the other services yet, so it works only while they run without login.

There is no customer login yet. **Whoever knows a cart ID can read and change that cart.** The IDs are random and there is no way to list carts, but treat an ID like a password: keep it out of logs and shared links.
