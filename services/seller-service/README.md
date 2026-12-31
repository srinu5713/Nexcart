# Nexcart Seller Service

Registers the sellers of a marketplace (tenant), and controls whether they may trade. Other services, such as Offer, should accept a seller only while its status is `ACTIVE`.

## Lifecycle

| Action | Allowed from | Result |
|---|---|---|
| submit | `DRAFT`, `REJECTED` | `SUBMITTED` |
| approve | `SUBMITTED` | `ACTIVE` |
| reject | `SUBMITTED` | `REJECTED` |
| suspend | `ACTIVE` | `SUSPENDED` |
| reinstate | `SUSPENDED` | `ACTIVE` |
| close | any except `CLOSED` | `CLOSED`, which is final |

Submitting needs `legalName`, `countryCode` and `contactEmail`. The first two can no longer change after approval.

## Changing a seller
Every response with a seller carries an `ETag`, for example `"3"`. Send it back as `If-Match` with the next change.

- 428: `If-Match` is missing.
- 412: someone changed the seller after you read it. Read it again, then decide.
- 409: the change is not possible in the current status, or the code is taken.
- 422: details are missing for submission.

## Run locally (PowerShell, from this folder)

```powershell
Copy-Item .env.example .env
notepad .env          # set SELLER_DB_PASSWORD; never commit this file
.\scripts\start-local.ps1
```

In a second window:

```powershell
.\scripts\verify-seller.ps1
```

Swagger UI: http://localhost:18084/swagger-ui.html

## Rules
- The contract is `api/openapi/seller-api.yaml`. Change it first; never edit the generated Java.
- Never edit an applied migration; add a new version.

## Security
The `local` profile needs no login and accepts connections from this computer only. Every other profile requires a login. Until JWT authorization exists, `X-Tenant-Id` proves nothing, nothing stops a seller from approving itself, and the status history cannot say who made a change.
