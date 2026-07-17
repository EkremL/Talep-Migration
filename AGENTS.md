# AGENTS.md

Project Overview

This repository is a standalone Spring Boot data migration application.

The goal is to migrate data from a legacy Oracle schema to a new Oracle schema inside the same Oracle database environment.

The application will be developed on an internet-connected laptop, but it will run inside a closed intranet environment. Therefore, real database URLs, usernames, passwords, service names, hostnames, schema names, or any sensitive infrastructure details must not be committed to the repository.

The migration must be implemented gradually, table by table. Do not generate the full migration at once.

Technology Stack

Use the following stack:

Java 25
Spring Boot 4
Maven
Spring Data JPA
Lombok
Oracle JDBC Driver

Do not add unnecessary dependencies.

Do not add Spring Web unless explicitly requested. This project is a command-line migration application, not a REST API.

Do not introduce Spring Batch unless explicitly requested for a specific large-table migration.

Do not introduce MapStruct unless explicitly requested.

Do not use Java records. Use regular Java classes with Lombok.

Database Environment

There is one Oracle database with two different schemas/users.

The application must be able to connect to both schemas separately.

Known database users:

user2
userTest

Do not assume which one is the legacy schema and which one is the new schema unless it is explicitly confirmed in a task.

The application must be designed with two datasource sections:

app.datasource.legacy
app.datasource.new

Real connection details must never be hardcoded.

Use placeholder values in configuration files.

Example placeholder structure:

app:
datasource:
legacy:
jdbc-url: jdbc:oracle:thin:@//HOST:1521/SERVICE_NAME
username: LEGACY_SCHEMA_USER
password: LEGACY_SCHEMA_PASSWORD
driver-class-name: oracle.jdbc.OracleDriver

    new:
      jdbc-url: jdbc:oracle:thin:@//HOST:1521/SERVICE_NAME
      username: NEW_SCHEMA_USER
      password: NEW_SCHEMA_PASSWORD
      driver-class-name: oracle.jdbc.OracleDriver
Configuration Rules

Use application.yml for common, non-sensitive configuration.

Use application-intra.yml only with placeholder values unless the file is explicitly excluded from Git.

Never commit real credentials.

The application should run with a profile like:

java -jar data-migration-app.jar --spring.profiles.active=intra

Migration execution must be disabled by default.

Use properties similar to:

migration:
enabled: false
target: none

The app must not perform write operations unless migration.enabled=true.

If migration.enabled=false, the application should start and exit safely without performing migration.

If migration.target is missing or unknown, the application should fail safely with a clear message.

JPA must never create, update, drop, or validate the schema automatically.

Always use:

spring:
jpa:
hibernate:
ddl-auto: none

Do not generate schema-changing SQL unless explicitly requested.

Package Structure

Use a clear package structure similar to:

src/main/java/.../datamigration
├── config
│    ├── LegacyDbConfig.java
│    └── NewDbConfig.java
│
├── legacydb
│    ├── entity
│    └── repository
│
├── newdb
│    ├── entity
│    │    └── base
│    └── repository
│
├── migration
│    ├── mapper
│    ├── service
│    ├── writer
│    └── runner
│
└── common

Keep legacy database classes under legacydb.

Keep new database classes under newdb.

Keep transformation logic under migration.

Entity Rules

Use migration-specific entities.

Do not directly reuse entities from the main application.

Do not assume legacy and new entities have the same structure.

Legacy project tables do not have BaseEntity columns.

New project tables have BaseEntity-like columns.

Legacy migration entities should only contain columns that are required for reading and transforming data.

It is not necessary to define every legacy table column in the legacy migration entity.

New migration entities should contain only the columns needed for insert/update operations.

Avoid complex JPA relationships in migration entities.

Prefer direct foreign key ID fields in migration entities.

Example:

@Column(name = "TALEP_ILGILI_BURO")
private Long talepIlgiliBuroId;

Prefer this over:

@ManyToOne
private FormBurolar talepIlgiliBuro;

unless explicitly requested.

The real new application entity may use relationships, but the migration entity should usually write the FK column directly.

Avoid cascade operations in migration entities.

Avoid lifecycle hooks such as @PrePersist and @PreUpdate.

Do not use @GeneratedValue in migration target entities when preserving legacy IDs.

Number and ID Conversion Rules

Legacy Oracle numeric ID values may appear as decimal-looking values such as 19.00.

When migrating IDs and foreign keys, normalize these values to whole-number Java values.

Example:

Legacy value: 19.00
New value: 19
Java type: Long

Use Long for:

primary keys
foreign keys
ID-like numeric columns

For non-ID numeric fields, choose the Java type according to meaning and size:

Boolean for NUMBER(1) active/passive flags when the new entity expects Boolean
Integer for small counters/status fields
Short for fields explicitly modeled as Short
Long for large numeric values or preserved numeric codes
BigDecimal only when decimal precision must be preserved

Do not silently truncate non-ID decimal values unless the mapping document explicitly says the field is ID-like or whole-number-like.
unless explicitly requested.

New Base Entity Rules

The new project has common base columns in every entity.

In the migration project, create a migration-specific base entity such as BaseEntityNew.

The real application BaseEntity has audit annotations, but the migration-specific base entity must not use automatic auditing annotations.

The new base columns are:

AKTIF_MI
EKLEYEN_KULLANICI
GUNCELLEYEN_KULLANICI
CREATED_AT
UPDATED_AT

Recommended migration-specific base entity:

@MappedSuperclass
@Getter
@Setter
public abstract class BaseEntityNew {

    @Column(name = "AKTIF_MI")
    private Boolean aktifMi;

    @Column(name = "EKLEYEN_KULLANICI")
    private String ekleyenKullanici;

    @Column(name = "GUNCELLEYEN_KULLANICI")
    private String guncelleyenKullanici;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;
}

Do not use these annotations in migration base entities:

@EntityListeners(AuditingEntityListener.class)
@CreatedDate
@LastModifiedDate
@CreatedBy
@LastModifiedBy
@CreationTimestamp
@UpdateTimestamp

Migration code must explicitly set audit fields.

General default rules:

aktifMi: map from legacy active/status column if available; otherwise use null or a table-specific default documented in ENTITIES.md
ekleyenKullanici: use legacy creator/personnel ID if available; otherwise use "MIGRATION"
guncelleyenKullanici: use legacy updater/personnel ID if available; otherwise use the same legacy creator/personnel ID only when the table-specific mapping says so; otherwise use null
createdAt: use legacy operation/creation timestamp if available; otherwise use migration timestamp
updatedAt: use legacy operation/update timestamp if available; otherwise use null or the same value as createdAt only when the table-specific mapping says so
Mapping Rules

Every table migration must have an explicit mapper class.

Do not use generic reflection-based mapping.

Do not rely on automatic field-name matching.

Column names may differ between legacy and new schemas.

Example:

Legacy column: DURUM
New column: AKTIF_MI

Mapping must be explicit:

newEntity.setAktifMi(convertToBoolean(legacyEntity.getDurum()));

If the new column has no legacy equivalent, apply a documented default rule.

If the legacy column has no new equivalent, do not migrate it unless explicitly requested.

If a transformation rule is uncertain, add a TODO comment and ask for clarification.

Boolean Conversion Rules

New AKTIF_MI is modeled as Boolean and stored as NUMBER(1) in Oracle.

Legacy active/status fields may be stored as:

NUMBER
VARCHAR2
CHAR

Do not assume every table uses the same active representation.

Implement table-specific conversion methods when needed.

Examples may include:

1 -> true
0 -> false
"E" -> true
"H" -> false
"A" -> true
"P" -> false

Only use a conversion rule when it is documented in ENTITIES.md or confirmed in the task.

If the legacy values are unknown, add an open question or request sample values.

Foreign Key Rules

New application entities may use relationships, but migration entities should usually store FK columns directly as IDs.

Example:

@Column(name = "CEVAP_ILGILI_BURO")
private Long cevapIlgiliBuroId;

This avoids unnecessary entity loading and cascade behavior during migration.

If a legacy FK-like value is stored as NUMBER(19,2), convert it to Long.

If a legacy FK-like value is stored as VARCHAR2, convert it to Long only when the mapping document says the values are numeric IDs.

Special Lookup / Seed Table Rules

Some new tables do not exist in the legacy project.

These tables must be seeded or inserted manually by migration logic if needed.

Do not invent seed values.

If a new table has no legacy source, create a dedicated seed migration only when its values are documented.

Examples:

EVRAK_YETKI_TURLERI
YAPILAN_ISLEMLER
Migration Workflow

For each table, proceed in this order:

Read the relevant section in ENTITIES.md.
Confirm the migration status is ready.
Create the legacy migration entity.
Create the new migration entity.
Create the legacy repository.
Create the new repository.
Create the mapper.
Create the migration service.
Add validation notes or validation SQL.
Compile the project.
Do not proceed to the next table until the current table is reviewed.

Never implement multiple unrelated table migrations in a single step unless explicitly requested.

Repository Rules

Use Spring Data JPA repositories.

For lookup tables with small row counts, simple repository reads are acceptable.

For larger tables, do not use findAll().

For larger tables, use chunked reads with pagination or slices ordered by ID.

Example:

Slice<LegacyEntity> findAllByOrderByIdAsc(Pageable pageable);

Recommended starting chunk size:

lookup tables: simple read is acceptable
medium/large tables: 500 or 1000 rows per chunk

Use saveAll() for batch writes where appropriate.

Flush and clear the persistence context after each chunk when migrating large tables.

Transaction Rules

Use separate transaction managers for legacy and new datasources.

Read operations should use the legacy transaction manager when needed.

Write operations should use the new transaction manager.

For chunked writes, use a separate writer service so @Transactional is applied correctly through Spring proxying.

Avoid one massive transaction for large tables.

Prefer one transaction per chunk.

Safety Rules

Never drop data.

Never truncate tables.

Never delete data.

Never update production-like data destructively.

Never write destructive SQL unless explicitly requested.

Never enable automatic DDL generation.

Never store real credentials.

Never log passwords, connection strings, tokens, or sensitive data.

Before writing to the new schema, the migration target must be explicitly selected.

Runtime Rules

The application should support controlled execution through properties or command-line arguments.

Example:

java -jar data-migration-app.jar \
--spring.profiles.active=intra \
--migration.enabled=true \
--migration.target=burolar

If migration.enabled=false, the application should start and exit without performing migration.

If migration.target is missing or unknown, the application should fail safely with a clear message.

Validation Rules

Each migration should include validation guidance.

At minimum, provide count checks:

SELECT COUNT(*) FROM LEGACY_SCHEMA.TABLE_NAME;
SELECT COUNT(*) FROM NEW_SCHEMA.TABLE_NAME;

When applicable, also provide grouped checks.

Example:

SELECT DURUM, COUNT(*)
FROM LEGACY_SCHEMA.TABLE_NAME
GROUP BY DURUM;

SELECT AKTIF_MI, COUNT(*)
FROM NEW_SCHEMA.TABLE_NAME
GROUP BY AKTIF_MI;

For critical tables, include manual sample validation notes.

Example:

Compare 5-10 records by ID.
Check active/passive mapping.
Check created/updated dates.
Check creator/updater fields.
Check null-sensitive fields.
Check foreign key fields.
Check CLOB fields.
Check string-to-FK conversions.

Coding Style

Use Lombok.

Prefer:

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

Use builders only when they improve readability.

If inheritance is involved and builder is needed, use @SuperBuilder; otherwise prefer setters for clarity.

Avoid Java records.

Keep classes simple.

Use explicit names.

Avoid over-engineering.

Avoid clever abstractions too early.

This project should be boring, predictable, and safe.

Step-by-Step Discipline

Do not rush.

Do not generate full migrations for all tables at once.

Do not invent unknown table structures.

If old or new table columns are missing, ask for them.

If a mapping is ambiguous, ask before implementing.

If a default value is needed, document it.

If a field should be ignored, document why.

The preferred workflow is:

small lookup tables
→ validate configuration
→ validate read/write
→ validate BaseEntityNew fields
→ continue with more complex lookup tables
→ migrate main form tables
→ migrate or seed management/audit tables only when rules are clear
First Implementation Goal

The first implementation should only create the project skeleton:

Maven dependencies
package structure
application.yml
application-intra.yml with placeholders
legacy datasource config
new datasource config
BaseEntityNew
safe migration runner structure
no real table migration yet

The project must compile before adding real migration logic.
