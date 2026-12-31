# Nexcart Order Service

Turns a cart into an order with reserved stock, and completes it once it is paid.

## Operations

| Request | Effect |
|---|---|
| `POST /api/v1/orders` | Order a cart and reserve its stock |
| `GET /api/v1/orders/{orderId}` | Show the order |
| `POST /api/v1/orders/{orderId}/cancel` | Cancel an unpaid order and release its stock |
| `POST /api/v1/orders/{orderId}/confirm` | Record the payment and take the stock; only for the Payment service |

All of them can be repeated safely. Ordering the same cart again returns the same order.

## Status

| Status | Meaning | Next |
|---|---|---|
| `PENDING` | Stock is being reserved | `AWAITING_PAYMENT` or `CANCELLED` |
| `AWAITING_PAYMENT` | Stock is reserved until `payUntil`, 15 minutes after ordering | `CONFIRMING` or `CANCELLED` |
| `CONFIRMING` | Paid; the stock is being taken | `CONFIRMED` or `REVIEW_REQUIRED` |
| `CONFIRMED` | Paid and complete; the cart is deleted | final |
| `REVIEW_REQUIRED` | Paid, but reserved stock was lost; a person must refund or replace it | final |
| `CANCELLED` | See `cancelReason`: `REQUESTED`, `OUT_OF_STOCK` or `NOT_PAID` | final; the cart can be ordered again |

Every 30 seconds a background job cancels overdue orders and finishes those that are still `CONFIRMING`.

## Errors
- 404: no such order in this tenant.
- 409: not possible in the current status, the total changed, or the cart has an order with other items.
- 422: the cart is missing, empty, has problems, or there is not enough stock.
- 503: Cart or Inventory gave no answer. Repeat the same request; it continues where it stopped.

## Run locally (PowerShell, from this folder)
Start Catalog, Inventory, Seller, Offer and Cart first (ports 18081 and 18083 to 18086).

```powershell
Copy-Item .env.example .env
notepad .env          # set ORDER_DB_PASSWORD; never commit this file
.\scripts\start-local.ps1
```

In a second window:

```powershell
.\scripts\verify-order.ps1
```

Swagger UI: http://localhost:18087/swagger-ui.html

## Rules
- The contract is `api/openapi/order-api.yaml`. Change it first; never edit the generated Java.
- Never edit an applied migration; add a new version.

## Security
The `local` profile needs no login and accepts connections from this computer only. Every other profile requires a login. Order sends no credentials to Cart and Inventory yet, so it works only while they run without login.

**Until service logins exist, anyone who can reach this service and knows an order ID can confirm the order without paying.** Do not make it reachable for others before that is solved.
