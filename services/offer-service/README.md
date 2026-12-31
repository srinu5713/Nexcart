# Nexcart Offer Service

An offer is one seller's price for one Catalog variant in one condition (`NEW`, `REFURBISHED` or `USED`). Several sellers can offer the same variant.

## Lifecycle

| Action | Allowed from | Result |
|---|---|---|
| publish | `DRAFT`, `PAUSED` | `PUBLISHED` |
| pause | `PUBLISHED` | `PAUSED` |
| archive | any except `ARCHIVED` | `ARCHIVED`, which is final |

A seller can have one open (not archived) offer per variant and condition.

## Asking other services
Creating an offer needs an `ACTIVE` seller and an existing variant. Publishing needs an `ACTIVE` seller, product and variant. Offer asks Seller and Catalog directly, with a 1 second connect and a 2 second read timeout. Without a clear answer it changes nothing and returns 503.

**The check happens only at those moments.** If a seller is suspended or a variant archived later, a published offer stays `PUBLISHED`. Cart and Order must check again before selling.

## Changing an offer
Every response with an offer carries an `ETag`, for example `"3"`. Send it back as `If-Match` with the next change.

- 409: not possible in the current status, or an open offer already exists.
- 412: someone changed the offer after you read it. Read it again, then decide.
- 422: the seller or variant cannot be offered.
- 428: `If-Match` is missing.
- 503: Seller or Catalog gave no answer. Try again.

Prices are decimal strings above zero, with no more decimals than the currency has: `"499.50"` INR, `"500"` JPY.

## Run locally (PowerShell, from this folder)
Start Catalog and Seller first (ports 18081 and 18084).

```powershell
Copy-Item .env.example .env
notepad .env          # set OFFER_DB_PASSWORD; never commit this file
.\scripts\start-local.ps1
```

In a second window:

```powershell
.\scripts\verify-offer.ps1
```

Swagger UI: http://localhost:18085/swagger-ui.html

## Rules
- The contract is `api/openapi/offer-api.yaml`. Change it first; never edit the generated Java.
- Never edit an applied migration; add a new version.

## Security
The `local` profile needs no login and accepts connections from this computer only. Every other profile requires a login. Offer does not send credentials to Seller or Catalog yet, so it works only while they run without login; elsewhere it answers 503. Until JWT authorization exists, `X-Tenant-Id` proves nothing and any caller can change any seller's offers.
