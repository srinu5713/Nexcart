# ADR-0003: Catalog Persistence Architecture

Status: Accepted
Service: Nexcart Catalog Service
Milestone: NC-M001.3B

## 1. Context

Nexcart is an enterprise-grade, multi-tenant,
AI-enabled commerce platform.

Catalog Service requires persistent storage for:

- Products
- Product variants
- Attribute definitions
- Attribute sets
- Attribute set memberships

The persistence architecture must support
tenant isolation, configurable product attributes,
schema evolution, and independent microservices.

## 2. Decision

### 2.1 Database

PostgreSQL 17 is selected as the database
for Catalog Service.

Catalog Service owns its database.

Other microservices must not directly modify
Catalog Service tables.

### 2.2 Multi-Tenancy

The initial implementation uses a shared
database with tenant-scoped records.

Each catalog entity contains a tenant_id.

Tenant-aware foreign keys prevent references
between records belonging to different tenants.

Application-level authorization and trusted
tenant identity propagation remain pending.

### 2.3 Schema Management

Flyway manages database schema migrations.

Migration files are located at:

src/main/resources/db/migration/

The initial migration is:

V1__create_catalog_schema.sql

Hibernate schema generation is disabled.

Hibernate uses:

ddl-auto: validate

Previously applied migrations must not be
modified. Schema changes require new migrations.

### 2.4 Persistence Technology

Spring Data JPA and Hibernate provide
the persistence implementation.

Domain models remain independent of JPA.

Persistence entities and mappers reside
in the infrastructure layer.

### 2.5 Attribute Storage

Product and variant attribute values
are stored using PostgreSQL JSONB.

Attribute definitions and attribute sets
are stored relationally.

Domain validation is responsible for
validating attribute values against their
definitions.

Database JSONB constraints provide structural
validation but do not replace domain validation.

### 2.6 Database Constraints

The initial schema defines:

- UUID primary keys
- Tenant-scoped product slug uniqueness
- Tenant-scoped variant SKU uniqueness
- Tenant-aware foreign keys
- Product and variant lifecycle constraints
- Timestamp consistency constraints
- JSONB structural constraints

Concurrent variant configuration uniqueness
remains pending.

### 2.7 Configuration and Secrets

Application configuration uses application.yaml.

Secrets are supplied through environment
variables.

Local development uses an untracked .env file.

.env.example documents required variables
without containing credentials.

Production secrets must be supplied through
an approved secrets-management mechanism.

### 2.8 Local Infrastructure

PostgreSQL runs in a container.

The database is exposed locally on port 15432.

Catalog Service uses port 18081.

Container execution may use Docker-compatible
or Podman tooling.

## 3. Consequences

### Benefits

- Independent database ownership
- Explicit schema versioning
- Tenant-aware relational integrity
- Flexible product attributes
- Separation of domain and persistence
- Portable container-based development

### Trade-offs

- Additional domain-to-entity mapping
- Runtime validation of JSONB values
- More complex tenant-aware queries
- Database migration maintenance

## 4. Deferred Capabilities

- Database-level row security
- Trusted tenant-context propagation
- Attribute schema versioning
- Transaction-safe variant uniqueness
- Database integration tests
- Database backup and recovery procedures
- Production secrets management
