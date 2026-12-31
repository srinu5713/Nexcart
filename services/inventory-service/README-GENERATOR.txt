NC-M003 Interface generation setup

This package adds one reusable setup script in infra/build. It does not contain handwritten Java interfaces.

1. Extract into inventory-service root.
2. Ensure api/openapi/inventory-api.yaml is the 14-operation Batch 2 contract.
3. Run: .\infra\build\configure-openapi-generator.ps1
4. Run: mvn generate-sources -DskipTests
5. Inspect: Get-ChildItem target\generated-sources\openapi -Recurse -Filter '*Api.java' | Select-Object FullName
6. Check generated method signatures before wiring compilation.

The script backs up pom.xml, refuses to overwrite an existing OpenAPI plugin, and deliberately does not add generated sources to the compiler yet. Spring Boot 4.2 compatibility and dependencies must be reviewed after generation. Do not modify generated Java files.

The generator config YAML from the prior batch is documentation only; the Maven plugin configuration is the executable source of truth.
