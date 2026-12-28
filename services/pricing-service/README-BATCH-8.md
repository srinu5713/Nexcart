# NC-M002 Batch 8: Build and runtime verification

This is a non-destructive verification batch. It contains no Java code, YAML contracts, migrations, or secrets. Your reported Batch 7C extraction is not proof of compilation, so this is the correct next checkpoint before adding more code.

## Install (PowerShell, from services/pricing-service)

```powershell
Expand-Archive -LiteralPath "C:\path\to\Nexcart_Pricing_Batch_8_Verification.zip" -DestinationPath . -Force
```

## Execute in order

1. Compile and package (no test execution):

```powershell
.\scripts\01-compile.ps1
```

2. Start PostgreSQL and Spring Boot (keep this terminal open):

```powershell
.\scripts\02-start-local.ps1
```

3. In another PowerShell terminal, from the same service directory:

```powershell
.\scripts\03-verify-http.ps1
```

If PowerShell execution policy blocks scripts, invoke them using `powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\01-compile.ps1` (substitute the script name for each step). Do not change machine-wide execution policy.

## Expected evidence

- Maven: BUILD SUCCESS.
- Docker Compose: Pricing PostgreSQL container healthy (inspect `docker compose -f infra/compose.yaml ps`).
- Startup: Flyway V1 migration successful and Hibernate validation successful.
- HTTP: actuator, generated docs, swagger config, three static YAMLs return 200.
- Swagger config contains all three dropdown URLs.
- Generated docs contain representative Pricing paths.

## Important caveats

- The supplied `infra/compose.yaml` has not been inspected here. Check it uses the intended port 15433 and database variables before running.
- Do not share `.env` or credentials.
- An existing applied V1 migration must not be overwritten.
- If compilation fails, share `pricing-build.log` error lines. Generated DTO type mismatches are possible in Batch 7A/7B.
- If startup fails, capture Flyway, Hibernate or dependency-injection errors, not just the last line.
- The static Swagger YAML and generated `/v3/api-docs` are different checks.
- This batch does not test tenant authorization, CRUD correctness, pricing resolution, or concurrency.

## Next batch

After successful startup and Swagger checks: Postman end-to-end regression collection, environment, unique test data, negative cases, and any fixes required by real runtime behavior.
