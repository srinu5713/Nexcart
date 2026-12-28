# NC-M002 Batch 12A: Price List CRUD and lifecycle completion

This is a grouped, non-destructive overlay based on the Batch 6 implementation and the exact PriceListsApi signatures supplied earlier.

## Contents
- Complete replacement `DefaultPriceListApplicationService.java`: explicit Spring injection constructor, transactional CRUD/lifecycle orchestration, tenant-scoped lookups, duplicate-code precheck.
- `scripts/verify-price-lists-12a.ps1`: full Price List CRUD and lifecycle HTTP smoke verification.

## Install from services/pricing-service

```powershell
$zip = Get-ChildItem 'C:\Users\bonthar\Downloads' -Filter '*12A*.zip' | Sort-Object LastWriteTime -Descending | Select-Object -First 1
if (-not $zip) { throw 'Batch 12A ZIP not found in Downloads' }
Copy-Item 'src/main/java/com/nexcart/pricing_service/application/service/DefaultPriceListApplicationService.java' 'src/main/java/com/nexcart/pricing_service/application/service/DefaultPriceListApplicationService.java.before-12A' -Force
Expand-Archive -LiteralPath $zip.FullName -DestinationPath . -Force
mvn clean compile -DskipTests
```

Restart Spring Boot and run in another PowerShell window:

```powershell
.\scripts\verify-price-lists-12a.ps1
```

## Intentional design choices
- No new Price List endpoints or schema changes: existing seven operations cover the core contract.
- `DRAFT -> ACTIVE -> ARCHIVED`; draft-only metadata updates and deletion; deletion requires no entries.
- Repository and database uniqueness checks protect `(tenant_id, code)`; concurrent duplicate requests rely on the DB constraint.
- The application service controls transaction boundaries. The controller and generated API remain unchanged.
- This batch does not add seller offers, default currency, Catalog database foreign keys, or implicit activation rules.

## Status and next steps

This ZIP is structurally checked but has not been compiled or run against your Windows project. The smoke script creates isolated synthetic tenant IDs and INR test data; it does not delete existing user data.

Batch 12B: complete Entry CRUD and bulk integration review. Batch 12C: resolution implementation review. After implementation, create Postman end-to-end regression, then hardening as requested.

Known future work: client-side optimistic version preconditions, authenticated tenant identity, race-condition tests, and precise validation/error mapping.
