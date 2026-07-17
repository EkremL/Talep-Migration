CODEX_TASKS.md
Purpose

This file lists the controlled implementation tasks for Codex.

Do not skip steps.

Do not implement future tasks early.

Always read AGENTS.md and ENTITIES.md before making changes.

Current Rule

The migration must be implemented safely and incrementally.

Start with the project skeleton only.

Then migrate lookup tables first.

Main form tables contain thousands of rows and may contain more than 100,000 records. They must be handled with a large-table migration strategy.

Do not start main form table migrations until lookup migrations are reviewed.

Phase 1: Project Skeleton
Task 1.1 - Initialize Project Structure

Prompt for Codex:

Read AGENTS.md and ENTITIES.md carefully.

Create only the initial Spring Boot migration project skeleton.

Requirements:
- Java 25
- Spring Boot 4
- Maven
- Spring Data JPA
- Lombok
- Oracle JDBC
- No Spring Web
- No MapStruct
- No Java records

Important:
- Do not add Spring Batch in the initial skeleton.
- Spring Batch may be considered later only for large form-table migrations.

Create package structure:
- config
- legacydb.entity
- legacydb.repository
- newdb.entity.base
- newdb.entity
- newdb.repository
- migration.mapper
- migration.service
- migration.writer
- migration.runner
- common

Create placeholder configuration files:
- application.yml
- application-intra.yml

Do not add real credentials.

Create a migration-specific BaseEntityNew without auditing annotations.

Create datasource configuration for:
- legacy datasource
- new datasource

Use ddl-auto=none.

Create a safe runner that exits without migration when migration.enabled=false.

Do not implement any real table migration yet.

Make sure the project compiles.

Expected result:

Project compiles.
No real migration is implemented.
No credentials are committed.
No destructive operations exist.
Spring Batch is not added yet.
Phase 2: Lookup Table Migrations

Lookup tables are small tables.

Expected size:

Approximately 50-100 records per lookup table.

For lookup tables:

Spring Data JPA repositories are enough.
Simple reads are acceptable.
findAll() may be used only for small lookup tables.
Spring Batch must not be used for lookup tables.
Keep implementations simple and readable.

Recommended first real migration target:

BUROLAR

Reason:

Small lookup table
Simple mapping
Tests legacy/new DB connections
Tests ID preservation
Tests BaseEntityNew mapping
Tests active/status conversion

Task 2.1 - Implement BUROLAR Migration

Prompt for Codex:

Read AGENTS.md and ENTITIES.md.

Implement only the BUROLAR migration.

Do not implement any other table.

Use migration-specific entities.

Legacy table:
- BUROLAR
- columns: ID, NAME, DURUM

New table/entity:
- BUROLAR or FormBurolar
- ID
- NAME
- BaseEntityNew fields

Mapping:
- legacy.ID -> new.ID
- legacy.NAME -> new.NAME
- legacy.DURUM -> new.AKTIF_MI

Use an explicit mapper class.

Do not use @GeneratedValue.

Use Spring Data JPA repositories.

Since this is a small lookup table, simple read is acceptable.

Do not introduce Spring Batch for this migration.

Add a clear TODO/open question for the exact DURUM-to-Boolean conversion if it is not confirmed.

Add validation SQL comments or documentation.

Make sure the project compiles.

Review checklist:

- Does it preserve ID?
- Does it avoid @GeneratedValue?
- Does it use BaseEntityNew?
- Does it avoid auditing annotations?
- Does it avoid destructive SQL?
- Does it avoid Spring Batch for lookup migration?
- Does it compile?

Phase 3: Other Lookup Tables

After BUROLAR is reviewed and tested, continue lookup migrations in this order:

ILLER
ASD_TURLERI
TUTANAK_BIRIM
EVRAK_YETKI_TURLERI seed table

Rules for this phase:

Do not use Spring Batch.
Use simple JPA repositories.
findAll() is acceptable only because these are small lookup/seed tables.
Keep each lookup migration independent.
Do not implement multiple lookup migrations in one task unless explicitly requested.
Phase 4: Large Form Table Migrations

The following tables are large form tables and may contain thousands or more than 100,000 records:

TALEP_FORMU
CEVAP_FORMU
OP_FORMU
TUTANAK_FORMU

These tables must not be migrated with simple findAll().

For these tables, use a large-table strategy.

Allowed strategies:

Strategy A: Chunked Spring Data JPA migration
Strategy B: Spring Batch migration

Default starting strategy:

Use chunked Spring Data JPA first unless the task explicitly requests Spring Batch.

Spring Batch may be introduced for these large tables if:

row count is high,
restartability is needed,
retry/skip logic is needed,
progress tracking is needed,
memory usage becomes a concern,
the user explicitly requests a batch-based implementation.

Do not introduce Spring Batch for the whole project automatically.

Introduce it only when implementing a specific large form-table migration.

Large Table JPA Rules

If using chunked Spring Data JPA:

Do not use findAll().
Use Slice or Page queries ordered by ID.
Recommended initial chunk size: 500.
Use one write transaction per chunk.
Use a separate writer service so @Transactional is applied through Spring proxying.
Use saveAll().
Flush after each chunk.
Clear the persistence context after each chunk.
Log progress after each chunk.
Fail safely with a clear error message.

Example repository style:

Slice<LegacyTalepFormu> findAllByOrderByIdAsc(Pageable pageable);
Spring Batch Rules

If Spring Batch is requested for a large form table:

Add Spring Batch dependency only at that point.
Configure a dedicated job for the specific table.
Do not create generic over-engineered batch infrastructure too early.
Use chunk-oriented processing.
Recommended initial chunk size: 500.
Use a reader, processor, and writer.
Reader reads from legacy schema.
Processor maps legacy entity/row to new entity.
Writer writes to new schema.
Keep mapping logic in explicit mapper classes.
Do not perform destructive operations.
Do not auto-start all jobs accidentally.
Job execution must be controlled through migration.target.

Large Form Table Implementation Order

Implement large form tables only after lookup tables are stable.

Recommended order:

TALEP_FORMU
CEVAP_FORMU
OP_FORMU
TUTANAK_FORMU

Reason:

TALEP_FORMU is referenced by CEVAP_FORMU.
CEVAP_FORMU depends on TALEP_FORMU.
OP_FORMU and TUTANAK_FORMU have separate mappings but still depend on lookup tables.
TUTANAK_FORMU may later be referenced by IMHA_TUTANAK_ID fields.
Phase 4.1: TALEP_FORMU Migration

Prompt for Codex:

Read AGENTS.md and ENTITIES.md.

Implement only TALEP_FORMU migration.

This is a large form table and may contain more than 100,000 records.

Do not use findAll().

Use chunked Spring Data JPA unless this task explicitly says to use Spring Batch.

Required approach:
- Read legacy rows in chunks ordered by ID.
- Recommended chunk size: 500.
- Map each legacy row using an explicit mapper.
- Write new rows using a separate writer service.
- Use one transaction per write chunk.
- Flush and clear after each chunk.
- Log progress after each chunk.

Do not use @GeneratedValue.

Use direct FK ID fields in migration entities instead of relationship objects.

Do not implement CEVAP_FORMU, OP_FORMU, or TUTANAK_FORMU in this task.

Add TODO/open questions for unresolved mappings such as EVRAK_YETKI -> EVRAK_YETKISI.

Make sure the project compiles.

Phase 4.4: TUTANAK_FORMU Migration

Prompt for Codex:

Read AGENTS.md and ENTITIES.md.

Implement only TUTANAK_FORMU migration.

This is a large form table and may contain thousands of records.

Do not use findAll().

Use chunked Spring Data JPA unless this task explicitly says to use Spring Batch.

Required approach:
- Read legacy rows in chunks ordered by TUTANAK_ID.
- Recommended chunk size: 500.
- Map each legacy row using an explicit mapper.
- Write new rows using a separate writer service.
- Use one transaction per write chunk.
- Flush and clear after each chunk.
- Log progress after each chunk.

Do not use @GeneratedValue.

Use direct FK ID fields in migration entities instead of relationship objects.

Important:
- TUTANAK_BIRIM in this table maps to ILLER.
- TUTANAK_SAHIP maps to TUTANAK_BIRIM lookup table.
- These legacy values may require string-to-Long conversion.

Do not implement TALEP_FORMU, CEVAP_FORMU, or OP_FORMU in this task.

Make sure the project compiles.
Optional Phase 4B: Spring Batch Version for Large Tables

Use this phase only if the user explicitly decides to use Spring Batch for one or more large form tables.

Do not apply this phase automatically.

Task 4B.1 - Add Spring Batch Infrastructure for One Table

Prompt for Codex:

Read AGENTS.md and ENTITIES.md.

Add Spring Batch only for the specified large table migration: <TABLE_NAME>.

Do not convert existing lookup migrations to Spring Batch.

Do not create jobs for unrelated tables.

Requirements:
- Add Spring Batch dependency.
- Create one batch job for <TABLE_NAME>.
- Use chunk-oriented processing.
- Use a reader that reads from the legacy datasource.
- Use a processor that delegates mapping to the existing explicit mapper.
- Use a writer that writes to the new datasource.
- Recommended chunk size: 500.
- Job execution must be controlled by migration.target.
- Do not auto-run all jobs.
- Do not perform destructive operations.
- Keep the implementation simple and table-specific.
- Make sure the project compiles.

Phase 5: Operation / Audit Tables

YAPILAN_ISLEMLER has no legacy source.

No migration will be performed for YAPILAN_ISLEMLER.

No seed will be performed for YAPILAN_ISLEMLER.

This table does not exist in the legacy project.

No rows should be inserted into this table by this migration app.

It should remain empty after the legacy data migration.

The new application will populate this table later for future update/request operations.

Do not create a YAPILAN_ISLEMLER migration entity, repository, mapper, service, writer, seed service, or migration runner target.

Safety Checklist Before Every Codex Task

Before accepting generated code, check:

- No real credentials
- No truncate/drop/delete
- No ddl-auto other than none
- No @GeneratedValue on preserved IDs
- No auditing annotations in BaseEntityNew
- No unexpected relationships/cascade in migration entities
- No findAll() on large form tables
- Chunking exists for TALEP_FORMU, CEVAP_FORMU, OP_FORMU, and TUTANAK_FORMU
- Spring Batch is not introduced unless explicitly requested for a large table
- Clear mapper logic
- Project compiles
