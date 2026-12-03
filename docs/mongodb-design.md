# MongoDB design for the Loan Origination System

This guide describes the backend's MongoDB collections, their relationships, the dependencies that enable them, and the local setup. The authoritative schema changes are in `src/main/resources/db/changelog/changes/`; the master changelog loads them in order.

## System diagram

```mermaid
flowchart LR
  API[Spring Boot REST API] --> SD[Spring Data MongoDB repositories]
  API --> LB[Liquibase MongoDB migrations]
  SD --> DB[(MongoDB database: los)]
  LB --> DB
  DB --> C[customers]
  DB --> P[loan_products]
  DB --> A[loan_applications]
  A -->|customerId| C
  A -->|productId and productSnapshot| P
  A --> CR[credit_reports]
  A --> UW[underwriting_decisions]
  A --> O[loan_offers]
  A --> D[disbursements]
  A --> F[documents metadata]
  F --> G[(GridFS file content)]
  DB --> U[users]
  U -->|roleIds| R[roles]
  R -->|permissionIds| PM[permissions]
  U --> S[auth_sessions]
  U --> LA[login_attempts]
  DB --> AL[audit_logs]
  DB --> OB[outbox]
```

The arrows show logical references, not MongoDB-enforced foreign keys. Application code must validate references and handle deletes or orphaned records. `documents` stores file metadata and a GridFS ID; file bytes belong in GridFS, not in the metadata document.

## Collections and why they exist

| Collection | Purpose and design |
| --- | --- |
| `customers` | Applicant identity and contact data, embedded address, KYC status. CIF is unique; a hash of the national ID can be uniquely indexed when present. |
| `loan_products` | Reusable product terms. The application keeps a `productSnapshot` so historical applications retain the terms applied at origination time. |
| `loan_applications` | Main aggregate for an application. Embeds bounded employment, collateral, and status-history data; references customer and product. Application number is unique. |
| `credit_reports` | External credit bureau result records, separate because an application can have multiple pulls and payload sizes/lifecycles differ. |
| `underwriting_decisions` | Decision history kept separately from the application workflow state. |
| `loan_offers` | Terms offered to an applicant with expiry and acceptance state. |
| `disbursements` | Payment transactions, with unique transaction reference and status. |
| `documents` | Document metadata and GridFS file reference; searchable by application and document type. |
| `audit_logs` | Append-oriented record of actor, action, and entity changes. Avoid storing unnecessary sensitive fields in before/after snapshots. |
| `outbox` | Events awaiting publication, supporting reliable event delivery after a database update. Sent entries expire after seven days per the current index. |
| `users` | Backend operator accounts, password/OTP hashes, lockout state, and role IDs. |
| `roles` | Named access roles and permission IDs. |
| `permissions` | Unique permission codes and resource/action metadata. |
| `auth_sessions` | Hashed refresh-token sessions with expiry and revocation data. Expired sessions are removed by a TTL index. |
| `login_attempts` | Authentication attempt history with a 90-day TTL retention index. |

### Relationship sketch

```mermaid
erDiagram
  CUSTOMERS ||--o{ LOAN_APPLICATIONS : submits
  LOAN_PRODUCTS ||--o{ LOAN_APPLICATIONS : selected_by
  LOAN_APPLICATIONS ||--o{ CREDIT_REPORTS : has
  LOAN_APPLICATIONS ||--o{ UNDERWRITING_DECISIONS : receives
  LOAN_APPLICATIONS ||--o{ LOAN_OFFERS : receives
  LOAN_APPLICATIONS ||--o{ DISBURSEMENTS : funds
  LOAN_APPLICATIONS ||--o{ DOCUMENTS : includes
  USERS }o--o{ ROLES : assigned
  ROLES }o--o{ PERMISSIONS : grants
  USERS ||--o{ AUTH_SESSIONS : owns
```

## Embed or reference

- Embed small, bounded values read and changed with their parent: customer address; application employment/collateral; and a capped status history. The current validator caps collateral at 20 and status history at 200 entries.
- Reference independently updated, potentially growing, or independently queried records: credit reports, decisions, offers, disbursements, documents, sessions, and audit entries.
- Keep a product snapshot on an application so changing a product later does not rewrite historical loan terms.
- MongoDB does not enforce relationships. Validate referenced records in the service layer, and use transactions where a multi-document operation must commit atomically. The local replica-set setup enables transaction-capable topology.
- Use `Decimal128` for currency/rates and UTC instants for timestamps. Do not use binary floating point for money.

## Backend dependencies

Dependencies are declared in `build.gradle` and Gradle resolves them during a build (`./gradlew build`). No separate MongoDB Java driver install is needed.

| Dependency | Role |
| --- | --- |
| `spring-boot-starter-data-mongodb` | Spring Data repositories, Mongo template, and MongoDB driver integration. |
| `liquibase-core` | Migration engine. |
| `liquibase-mongodb:5.0.0` | MongoDB change types used by the YAML changelogs. |
| `spring-boot-starter-validation` | Request/entity validation; complements database JSON Schema validation. |

Spring Boot web/security/mail, JWT, Lombok, and MapStruct are also declared; they support the wider API/authentication and mapping layers rather than MongoDB persistence itself. The project currently targets Java 25 and Spring Boot 4.2.0, so install a compatible JDK 25 before building.

## Install and run locally

### Option 1: Docker Compose

From `loan-origination-system-api/`, provide the required secrets and SMTP settings, then start the stack:

```bash
export LOS_AUTH_BOOTSTRAP_PASSWORD='use-a-unique-local-password'
export LOS_AUTH_JWT_SECRET="$(openssl rand -base64 32)"
export SPRING_MAIL_HOST='your-smtp-host'
export SPRING_MAIL_USERNAME='your-smtp-user'
export SPRING_MAIL_PASSWORD='your-smtp-password'
docker compose up --build
```

Compose starts MongoDB 7 as a single-node replica set, initializes `rs0`, then starts the API. The API listens on `http://localhost:8080/api/v1`. MongoDB is exposed on host port `27018`; its data is stored in the named `mongo-data` volume. Stop with `docker compose down`; the volume remains. To intentionally erase local database data, use `docker compose down -v`.

### Option 2: API on the host

Start the Compose MongoDB service first (`docker compose up -d mongo mongo-init`), then configure the API to connect to the host-mapped port:

```bash
export SPRING_DATA_MONGODB_URI='mongodb://localhost:27018/los?replicaSet=rs0&directConnection=true'
export LOS_AUTH_BOOTSTRAP_PASSWORD='use-a-unique-local-password'
export LOS_AUTH_JWT_SECRET="$(openssl rand -base64 32)"
export SPRING_MAIL_HOST='your-smtp-host'
export SPRING_MAIL_USERNAME='your-smtp-user'
export SPRING_MAIL_PASSWORD='your-smtp-password'
./gradlew bootRun
```

Migrations run on API startup when `LOS_MIGRATION_ENABLED=true` (the default). Set it to `false` only when migrations are managed separately. Do not expose the development MongoDB port publicly.

## Migration and index behavior

- `db.changelog-master.yaml` orders the numbered change files. Add a new changeSet for schema changes; do not edit an already-applied changeSet because Liquibase records its checksum.
- Every collection has a MongoDB `$jsonSchema` validator with strict/error behavior. Keep these validators aligned with the Java entity representation and DTOs.
- Unique indexes enforce natural keys such as CIF, application number, username, email, and transaction reference. Check existing data for duplicates before introducing a new unique index.
- Compound indexes should match actual filters and sort order. For example, `(status, createdAt desc)` supports the application queue, while `(customerId, createdAt desc)` supports a customer's recent applications.
- TTL indexes delete asynchronously; they are retention mechanisms, not exact-time schedulers. Confirm retention policy before changing TTL durations.
- Back up before production migrations. Review generated index/migration effects and test migrations against a copy of production-like data before rollout.

## Items to align before production

1. **ID representation mismatch:** changelogs describe customer/application references as BSON `ObjectId`, but Java entities such as `Customer` use `UUID`; `MongoConfig` also assigns UUIDs to customers and users. The user/role/permission changelogs use `binData` UUID references. Decide on one consistent BSON representation for every ID and reference, then align entities, converters, validators, seed data, and existing documents. Do not run a type-changing migration blindly on existing records.
2. **Property-name mismatch:** the customer entity uses `phoneNumber`, while the changelog validator lists `phone`. Confirm explicit field naming/mapping and align the validator so valid writes are accepted and the intended fields are validated.
3. **Application persistence model:** several loan collections exist in changelogs but no corresponding Java entities/repositories appeared in the current backend tree. Add or confirm their persistence mappings before treating those collections as fully implemented.
4. **Index migration policy:** review indexes against real query patterns and expected volume. Add compound indexes only for observed access paths; excess indexes slow writes and consume storage.
5. **Sensitive data:** store a keyed/hash representation for identifiers when lookup permits, encrypt highly sensitive values where required, restrict database credentials, and avoid placing raw identity/financial payloads in logs or audit snapshots.

## Useful references in this repository

- Dependencies: `build.gradle`
- MongoDB URI and migration settings: `src/main/resources/application.yaml`
- Local replica-set and API services: `docker-compose.yaml`
- Migration master: `src/main/resources/db/changelog/db.changelog-master.yaml`
- Collection validators and indexes: `src/main/resources/db/changelog/changes/`
- UUID callbacks and Mongo auditing: `src/main/java/com/it_tola/loan_origination_system/config/MongoConfig.java`
- Liquibase startup integration: `src/main/java/com/it_tola/loan_origination_system/config/LiquibaseMongoConfig.java`
