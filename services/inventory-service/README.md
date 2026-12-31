# Nexcart NC-M003 Inventory Service

## Foundation
Spring Initializr owns `pom.xml`, Maven wrapper, main class and tests. This overlay adds configuration, initial Flyway schema, an API contract draft and one ADR. No controllers are implemented.

## Before extracting
Back up any existing `src/main/resources/application.yaml`, `db/migration/V1__inventory_foundation.sql`, and `README.md`. Do not overwrite a migration already applied to a database. If V1 exists, compare schemas and create a new V2 migration instead.

## Dependencies required in Spring Initializr POM
Spring Web, Spring Data JPA, PostgreSQL Driver, Flyway Migration, Validation, Actuator. For PostgreSQL 17 verify `flyway-database-postgresql` is present if Flyway reports unsupported database.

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
mvn spring-boot:run "-Dspring-boot.run.jvmArguments=-Duser.timezone=UTC" -DskipTests
```

In another terminal:

```powershell
Invoke-RestMethod http://localhost:18083/actuator/health
```

To verify migration, inspect `flyway_schema_history` with the DB credentials configured in `.env`. Do not print secrets.

## Safety
- Do not run `docker compose down -v`.
- If `.env` is not ignored by your generated `.gitignore`, add `.env` to it before committing.
- This package intentionally does **not** modify `pom.xml` or generated Spring Initializr Java classes.
- Contract is a draft, not yet served by Swagger or used for Java generation.
