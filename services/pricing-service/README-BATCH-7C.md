# NC-M002 Batch 7C: Generated interface implementations

This overlay contains three Spring REST controllers implementing the exact **14 method signatures** supplied from OpenAPI Generator 7.28.0.

## Install (PowerShell, from services/pricing-service)

```powershell
Expand-Archive -Path "$HOME\Downloads\Nexcart_Pricing_Batch_7C_Controllers.zip" -DestinationPath . -Force
mvn clean compile -DskipTests
```

Do not modify generated sources. These controllers inherit Spring MVC mappings from the generated interfaces and delegate through Batch 7B facades. They return 201 on create, 204 on delete, 200 otherwise.

## If compilation fails

Capture the exact Maven output, particularly errors in `PricingApiMapper` and `api/facade`. Those DTO setter/getter types were not included in the supplied API interface listing. Do not edit generated DTOs.

```powershell
mvn clean compile -DskipTests *> pricing-compile-log.txt
```

## Next checks (after BUILD SUCCESS)

1. Ensure PostgreSQL 17 container is healthy and `.env` values are loaded into the Java process. Never upload `.env`.
2. Run `mvn spring-boot:run -DskipTests` and inspect Flyway migration and Hibernate schema validation logs.
3. Check `/v3/api-docs/swagger-config`, `/openapi/*.yaml`, `/v3/api-docs` and `/swagger-ui.html` on port 18082.
4. Run sequential Postman CRUD and price-resolution requests with unique codes, tenant isolation, negative cases and lifecycle checks.

## Remaining hardening

- The earlier exception handler emits `ProblemDetail` rather than the YAML's `ErrorResponse` schema.
- The tenant header is not authenticated; protect before any non-local deployment.
- Verify database overlap constraint and optimistic locking behavior under concurrent requests.
- Verify Spring MVC inherited mappings are detected at runtime. Compilation alone is not Swagger proof.
- Confirm `application.yaml` is the only active application configuration; do not accidentally leave a competing `application.yml`.
