# NC-M002 combined Batch 12B + 12C

This overlay completes the **application-level resolution review** and provides grouped Entry CRUD and price-resolution checks. Existing Entry CRUD and bulk service implementations from Batches 10B/10C remain in place. No generated API, POM, YAML, or Flyway file is overwritten.

## Files

- `DefaultPriceResolutionApplicationService.java` (complete replacement): constructor selection, currency validation, deterministic specificity/priority comparison, single and bulk results.
- `verify-entry-crud-12b.ps1`: create, get, list/filter, update, delete.
- `verify-resolution-12c.ps1`: product fallback, variant precedence, bulk resolved/not-found.

## Install (from services/pricing-service)

```powershell
$zip = Get-ChildItem 'C:\Users\bonthar\Downloads' -Filter '*12B*12C*.zip' | Sort-Object LastWriteTime -Descending | Select-Object -First 1
if (-not $zip) { throw 'Combined Batch 12B/12C ZIP not found' }
Copy-Item 'src/main/java/com/nexcart/pricing_service/application/service/DefaultPriceResolutionApplicationService.java' 'src/main/java/com/nexcart/pricing_service/application/service/DefaultPriceResolutionApplicationService.java.before-12BC' -Force
Expand-Archive -LiteralPath $zip.FullName -DestinationPath . -Force
mvn clean compile -DskipTests
```

Restart Spring Boot. In another PowerShell window:

```powershell
.\scripts\verify-entry-crud-12b.ps1
.\scripts\verify-resolution-12c.ps1
```

## Architectural notes

- Entry mutations remain DRAFT-only, with overlap preflight and PostgreSQL exclusion constraint.
- Resolution only considers ACTIVE lists and matching currency, then variant specificity, then lower numeric priority; equal-priority ties return conflict.
- `effectiveAt` absent means current UTC instant. Validity windows remain half-open.
- Bulk resolution preserves input order and represents missing/conflicting prices per item.
- No cross-service Catalog database FK, seller offer ownership, discounts or default currency.

## Remaining before Postman

Run the scripts and inspect failures against the actual logs. Then generate the full Postman end-to-end collection. Later hardening: authenticated tenant identity, optimistic version preconditions, performance, concurrency, and additional negative cases.

The ZIP is structurally validated, not compiled against your local repository. No tests are executed by Maven.
