# Nexcart NC-M003 Inventory Service

## What it does
Tracks stock per location and SKU, and holds stock for orders through reservations. The contract is `api/openapi/inventory-api.yaml` (14 operations); Java interfaces are generated from it, so never edit them.

- `skuId` is an opaque identifier. Send the **offer ID**, so each seller has its own stock. With a variant ID, all sellers of that variant would share one count.
- Every stock change writes the balance and a `stock_movements` row in one transaction, so the movements always add up to the balance.
- Adjustments and all reservation actions need an `Idempotency-Key`. Repeating a request with the same key returns the original result; reusing the key for a different request gives 409.
- Reservations past `expiresAt` are released automatically every 60 seconds (`inventory.reservation-expiry.interval`).
- Errors: 400 invalid input, 404 not found in this tenant, 409 conflict with current state, 422 not allowed by stock rules (for example, not enough stock).

## Security
The `local` profile needs no login and accepts connections from this computer only. Every other profile requires a login. `X-Tenant-Id` is not proof of identity; JWT tenant authorization is still to be added.

## Database changes
Never edit an applied migration; add a new version instead.

## Windows PowerShell setup
From the service root:

```powershell
Copy-Item .env.example .env
notepad .env
```

Choose a unique local password. Never commit `.env`.

If the existing legacy database/container uses the same name, stop it before creating the new database. **Do not delete its volume.** Use a separate Compose project name to avoid accidental reuse:

```powershell
docker compose -p nexcart-inventory-clean --env-file .env -f infra/compose.yaml up -d
```

Load local environment variables for Maven in the current terminal (simple KEY=value file only):

```powershell
Get-Content .env | Where-Object { $_ -match '^[A-Za-z_][A-Za-z0-9_]*=' } | ForEach-Object {
  $key, $value = $_ -split '=', 2
  [Environment]::SetEnvironmentVariable($key, $value, 'Process')
}
mvn clean compile -DskipTests
mvn spring-boot:run "-Dspring-boot.run.profiles=local" "-Dspring-boot.run.jvmArguments=-Duser.timezone=UTC" -DskipTests
```

In another terminal:

```powershell
Invoke-RestMethod http://localhost:18083/actuator/health
```

To verify migration, inspect `flyway_schema_history` with the DB credentials configured in `.env`. Do not print secrets.

## Safety
- Do not run `docker compose down -v`.
- If `.env` is not ignored by your generated `.gitignore`, add `.env` to it before committing.
