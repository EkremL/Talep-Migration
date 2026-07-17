ENTITIES.md
Purpose

This document is the source of truth for legacy-to-new entity and column mappings.

Codex must read this file before implementing any migration.

Do not implement a table migration unless the relevant section is clear enough.

If a rule is ambiguous, ask for clarification instead of guessing.

Global Notes
Database
Database type: Oracle
Legacy and new schemas are in the same Oracle database.
The migration application will connect to two different users/schemas.
Known users: user2 and userTest
The exact legacy/new assignment must be confirmed before implementation.
Numeric Conversion

For numeric ID and FK columns:

Use Long for IDs and FK-like columns.
Legacy IDs may appear as decimal values such as 19.00.
These values must be normalized to whole-number IDs in the new schema.

Example:

Legacy value: 19.00
New value: 19
Java type: Long

For non-ID numeric fields:

Use Long, Integer, Short, or Boolean according to the new entity field type and business meaning.
Do not silently truncate non-ID decimal values unless explicitly documented.

New Base Entity

Every new project entity extends a BaseEntity-like class.

In the real new project, the BaseEntity is approximately:

@MappedSuperclass
public abstract class BaseEntity {
// AKTIF_MI
// EKLEYEN_KULLANICI
// GUNCELLEYEN_KULLANICI
// CREATED_AT
// UPDATED_AT
}

The base columns are:

Column	DB Type	Java Type	Notes
AKTIF_MI	NUMBER(1), check 0/1	Boolean	Comes from BaseEntity
EKLEYEN_KULLANICI	VARCHAR2(255 char)	String	Real app uses @CreatedBy
GUNCELLEYEN_KULLANICI	VARCHAR2(255 char)	String	Real app uses @LastModifiedBy
CREATED_AT	TIMESTAMP(9)	LocalDateTime	Real app uses creation timestamp annotation
UPDATED_AT	TIMESTAMP(9)	LocalDateTime	Real app uses update timestamp annotation

In the migration project, use a migration-specific BaseEntityNew without auditing annotations.

Do not repeat these base fields in every new entity section unless a table has a special rule.

Migration Entity Strategy

The real new application may use entity relationships such as:

private FormBurolar cevapIlgiliBuro;

However, migration-specific new entities should generally use direct FK ID columns instead:

@Column(name = "CEVAP_ILGILI_BURO")
private Long cevapIlgiliBuroId;

This avoids unnecessary entity loading, cascade behavior, and lazy-loading problems during migration.

Migration Order Suggestion

Recommended high-level order:

BUROLAR
ILLER
ASD_TURLERI
TUTANAK_BIRIM
EVRAK_YETKI_TURLERI seed table
TALEP_FORMU
CEVAP_FORMU
OP_FORMU
TUTANAK_FORMU

YAPILAN_ISLEMLER is intentionally excluded from migration and seeding. It should remain empty after legacy data migration.

This order may change after FK dependencies are confirmed.

1. BUROLAR
   Legacy Table

Table: BUROLAR

Legacy Column	DB Type	Notes
ID	NUMBER	ID
NAME	VARCHAR2(20)	Bureau name
DURUM	NUMBER	Active/status source

New Table / Entity

New table/entity: BUROLAR or FormBurolar

BaseEntityNew fields are inherited.

New Column	Java Type	DB Type	Source
ID	Long	NUMBER	Legacy ID
NAME	String	VARCHAR2(255 char)	Legacy NAME
AKTIF_MI	Boolean	NUMBER(1)	Legacy DURUM
Mapping Rules
Legacy Source	New Target	Rule
ID	ID	Preserve legacy ID
NAME	NAME	Direct map
DURUM	AKTIF_MI	Convert to Boolean
Ignored Legacy Columns

None.

Open Questions
Confirm exact conversion rule for DURUM to Boolean.
Confirm whether 1 -> true and 0 -> false.
2. EVRAK_YETKI_TURLERI
   Legacy Table

This table does not exist in the legacy project.

It is added in the new project to make document authority types manageable.

New Table / Entity

Table: EVRAK_YETKI_TURLERI

BaseEntityNew fields are inherited.

New Column	Java Type	Notes
ID	Long	ID
YETKI_ISMI	String	Authority type name
AKTIF_MI	Boolean	BaseEntityNew
EKLEYEN_KULLANICI	String	BaseEntityNew
GUNCELLEYEN_KULLANICI	String	BaseEntityNew
CREATED_AT	LocalDateTime	BaseEntityNew
UPDATED_AT	LocalDateTime	BaseEntityNew

Migration / Seed Rules

This is a new seed/lookup table.

No legacy table exists.

The old form tables store document authority as string values in EVRAK_YETKI.

The new form tables store this as an FK-like ID in EVRAK_YETKISI.

Do not invent seed IDs or names.

The exact mapping must be confirmed.

Example desired concept:

Legacy EVRAK_YETKI string -> EVRAK_YETKI_TURLERI.ID
Open Questions
What are the exact four legacy EVRAK_YETKI string values?
What IDs should be assigned to these values in EVRAK_YETKI_TURLERI?
Should seed IDs start from 1, or does the project expect values such as 0/1?
Should unknown or null EVRAK_YETKI values become null or a default authority type?
3. ILLER
   Legacy Table

Table: ILLER

Legacy Column	DB Type	Notes
ID	NUMBER(19,2)	ID
AKTIF	CHAR(1 char)	Active source
BOLGE	CHAR(1 char)	Not migrated
GRUP	CHAR(1 char)	Not migrated
ISIM	VARCHAR2(255)	City name
NUFUS	CHAR(1 char)	Not migrated
PLAKA	VARCHAR2(255)	Plate code

Special legacy data note:

There are 81 normal city records.
There is also a record with ID 82.
In the new schema, records with legacy ID 82 must be inserted with:
ID = 0
PLAKA = 0
New Table / Entity

Table/entity: ILLER

BaseEntityNew fields are inherited.

New Column	Java Type	Source
ID	Long	Legacy ID, except legacy 82 -> 0
ISIM	String	Legacy ISIM
PLAKA	String	Legacy PLAKA, except legacy ID 82 -> "0"
AKTIF_MI	Boolean	Legacy AKTIF

Mapping Rules
Legacy Source	New Target	Rule
ID	ID	Preserve ID, except 82 -> 0
AKTIF	AKTIF_MI	Convert to Boolean
ISIM	ISIM	Direct map
PLAKA	PLAKA	Direct map, except legacy ID 82 -> "0"
BOLGE	none	Ignore
GRUP	none	Ignore
NUFUS	none	Ignore
Open Questions
Confirm exact conversion rule for AKTIF to Boolean.
Confirm whether legacy ID 82 always means the special zero city record.
Confirm whether PLAKA should be stored as string "0" or numeric-looking string 0.
4. ASD_TURLERI
   Legacy Table

Table: ASD_TURLERI

Legacy Column	DB Type	Notes
ID	NUMBER(19,2)	ID
DURUM	VARCHAR2(255)	Active/status source
TUR_ADI	VARCHAR2(255)	Type name
TUR_BUROID	NUMBER	Bureau-like value, not FK

Important note:

TUR_BUROID is not related to BUROLAR. There is no FK, but the data must be preserved.

New Table / Entity

Table/entity: ASD_TURLERI

BaseEntityNew fields are inherited.

New Column	Java Type	Source
ID	Long	Legacy ID
TUR_ADI	String	Legacy TUR_ADI
TUR_BUROID	Integer	Legacy TUR_BUROID
AKTIF_MI	Boolean	Legacy DURUM
Mapping Rules
Legacy Source	New Target	Rule
ID	ID	Preserve legacy ID
DURUM	AKTIF_MI	Convert to Boolean
TUR_ADI	TUR_ADI	Direct map
TUR_BUROID	TUR_BUROID	Preserve value; no FK
Open Questions
Confirm exact conversion rule for DURUM to Boolean.
Confirm whether TUR_BUROID values always fit into Integer.

5. TUTANAK_BIRIM
   Legacy Table

Table: TUTANAK_BIRIM

Legacy Column	DB Type	Notes
ID	NUMBER(19,2)	ID
BIRIM_ADI	VARCHAR2(255)	Unit name
DURUM	CHAR(1 char)	Active/status source
New Table / Entity

Table/entity: TUTANAK_BIRIM

BaseEntityNew fields are inherited.

New Column	Java Type	Source
ID	Long	Legacy ID
BIRIM_ADI	String	Legacy BIRIM_ADI
AKTIF_MI	Boolean	Legacy DURUM
Mapping Rules
Legacy Source	New Target	Rule
ID	ID	Preserve legacy ID
BIRIM_ADI	BIRIM_ADI	Direct map
DURUM	AKTIF_MI	Convert to Boolean
Open Questions
Confirm exact conversion rule for DURUM to Boolean.

6. CEVAP_FORMU
   Legacy Table

Table: CEVAP_FORMU

Legacy Column	DB Type	Notes
CEVAP_ID	NUMBER(19,2)	ID
AKTIF	VARCHAR2(255)	Active/status source
CEVAP_EVRAKNO	VARCHAR2(255)	Document number
CEVAP_ILGILI_BURO	NUMBER(10)	FK-like value to BUROLAR
CEVAP_MAKAM_AD	VARCHAR2(255)	Not migrated
CEVAP_PERSONELID	VARCHAR2(255)	Creator/updater source
CEVAP_PERSONEL_KADRO	VARCHAR2(255)	Not migrated
CEVAP_TARIHI	TIMESTAMP(6)	Reply date
CEVAP_YAZISI	CLOB	Reply text
DEGERLENDIR	CLOB	Not migrated
IMHA_TUTANAK	NUMBER(5)	Not migrated; do not confuse with new IMHA_TUTANAK_ID
ISLEM_TARIHI	TIMESTAMP(6)	Operation timestamp
CEVAP_VEREN_IL	NUMBER(19,2)	FK-like value to ILLER
TALEP_ID	NUMBER(19,2)	FK-like value to TALEP_FORMU
CEVAP_TEL_NUMARA	CLOB	Phone numbers
CEVAP_TC_NUMARA	CLOB	TC numbers
CEVAP_IMEI_NUMARA	CLOB	IMEI numbers
EVRAK_YETKI	VARCHAR2(255)	Legacy string authority value
New Table / Entity

Table/entity: CEVAP_FORMU

BaseEntityNew fields are inherited.

New Column	Java Type	Source
CEVAP_ID	Long	Legacy CEVAP_ID
AKTIF_MI	Boolean	Legacy AKTIF
EKLEYEN_KULLANICI	String	Legacy CEVAP_PERSONELID
GUNCELLEYEN_KULLANICI	String	Legacy CEVAP_PERSONELID
CREATED_AT	LocalDateTime	Legacy ISLEM_TARIHI
UPDATED_AT	LocalDateTime	Legacy ISLEM_TARIHI
ISLEM_TARIHI	LocalDateTime	Legacy ISLEM_TARIHI
CEVAP_ILGILI_BURO	Long	Legacy CEVAP_ILGILI_BURO; FK to BUROLAR
CEVAP_TARIHI	LocalDateTime	Legacy CEVAP_TARIHI
CEVAP_VEREN_IL	Long	Legacy CEVAP_VEREN_IL; FK to ILLER
TALEP_ID	Long	Legacy TALEP_ID; FK to TALEP_FORMU
CEVAP_EVRAKNO	String	Legacy CEVAP_EVRAKNO
CEVAP_TEL_NUMARA	String	Legacy CEVAP_TEL_NUMARA; CLOB / @Lob
CEVAP_TC_NUMARA	String	Legacy CEVAP_TC_NUMARA; CLOB / @Lob
CEVAP_IMEI_NUMARA	String	Legacy CEVAP_IMEI_NUMARA; CLOB / @Lob
CEVAP_YAZISI	String	Legacy CEVAP_YAZISI; CLOB / @Lob
ADMIN_ONAY	Integer	No legacy source; insert null
EVRAK_YETKISI	Long	Convert legacy EVRAK_YETKI string to EVRAK_YETKI_TURLERI ID
IMHA_EDILDI_MI	Short	No legacy source; insert null
IMHA_TUTANAK_ID	Long	No legacy source; insert null
EVRAK_SAYFA_SAYISI	Integer	No legacy source; insert null

Mapping Rules
Legacy Source	New Target	Rule
CEVAP_ID	CEVAP_ID	Preserve legacy ID
AKTIF	AKTIF_MI	Convert to Boolean
CEVAP_PERSONELID	EKLEYEN_KULLANICI	Direct map
CEVAP_PERSONELID	GUNCELLEYEN_KULLANICI	Direct map for one-time migration
ISLEM_TARIHI	CREATED_AT	Direct map for one-time migration
ISLEM_TARIHI	UPDATED_AT	Direct map for one-time migration
ISLEM_TARIHI	ISLEM_TARIHI	Direct map
CEVAP_ILGILI_BURO	CEVAP_ILGILI_BURO	Convert to Long FK ID
CEVAP_TARIHI	CEVAP_TARIHI	Direct map
CEVAP_VEREN_IL	CEVAP_VEREN_IL	Convert to Long FK ID
TALEP_ID	TALEP_ID	Convert to Long FK ID
CEVAP_EVRAKNO	CEVAP_EVRAKNO	Direct map
CEVAP_TEL_NUMARA	CEVAP_TEL_NUMARA	CLOB to String
CEVAP_TC_NUMARA	CEVAP_TC_NUMARA	CLOB to String
CEVAP_IMEI_NUMARA	CEVAP_IMEI_NUMARA	CLOB to String
CEVAP_YAZISI	CEVAP_YAZISI	CLOB to String
EVRAK_YETKI	EVRAK_YETKISI	Convert string authority to FK ID
none	ADMIN_ONAY	Insert null
none	IMHA_EDILDI_MI	Insert null
none	IMHA_TUTANAK_ID	Insert null
none	EVRAK_SAYFA_SAYISI	Insert null

Ignored Legacy Columns
Legacy Column	Reason
CEVAP_MAKAM_AD	Not used in new project
CEVAP_PERSONEL_KADRO	Not used in new project
DEGERLENDIR	Not used in new project
IMHA_TUTANAK	Not used in new project; different from new IMHA_TUTANAK_ID
Important Notes

Do not confuse legacy IMHA_TUTANAK with new IMHA_TUTANAK_ID.

The new IMHA_TUTANAK_ID is a FK to TUTANAK_FORMU and has no legacy source.

Open Questions
Confirm exact conversion rule for AKTIF to Boolean.
Confirm exact mapping from legacy EVRAK_YETKI string values to EVRAK_YETKI_TURLERI.ID.
Confirm whether null legacy EVRAK_YETKI should become null.
Confirm whether migration entity should write FK ID columns directly.

7. TALEP_FORMU
   Legacy Table

Table: TALEP_FORMU

Legacy Column	DB Type	Notes
ID	NUMBER(19,2)	ID
AKTIF	VARCHAR2(255)	Active/status source
EVRAK_SAYISI	VARCHAR2(255)	Document count
EVRAK_YETKI	VARCHAR2(255)	Legacy string authority value
EVRAKNO	VARCHAR2(255)	Document number
ISLEM_TARIHI	TIMESTAMP(6)	Operation timestamp
TALEP_EDEN_BIRIM	NUMBER(10)	New field is Long, no FK
TALEP_EDEN_BURO	VARCHAR2(255)	Preserved as String
TALEP_EDEN_KADRO	VARCHAR2(255)	New field is Long, no FK
TALEP_EDEN_PERSONELID	VARCHAR2(255)	Creator/updater source
TALEP_ILGILI_BURO	NUMBER(10)	FK-like value to BUROLAR
TALEP_MAKAM_AD	VARCHAR2(255)	Not migrated
TALEP_TARIHI	TIMESTAMP(6)	Request date
TALEP_YAZISI	CLOB	Request text
ASD_TURU	NUMBER(19,2)	FK-like value to ASD_TURLERI
TALEBE_ISLEM_YAPAN_BIRIM	NUMBER(19,2)	FK-like value to ILLER
TALEP_TEL_NUMARA	CLOB	Phone numbers
TALEP_TC_NUMARA	CLOB	TC numbers
TALEP_IMEI_NUMARA	CLOB	IMEI numbers
New Table / Entity

Table/entity: TALEP_FORMU

BaseEntityNew fields are inherited.

New Column	Java Type	Source
ID	Long	Legacy ID
AKTIF_MI	Boolean	Legacy AKTIF
EKLEYEN_KULLANICI	String	Legacy TALEP_EDEN_PERSONELID
GUNCELLEYEN_KULLANICI	String	Legacy TALEP_EDEN_PERSONELID
CREATED_AT	LocalDateTime	Legacy ISLEM_TARIHI
UPDATED_AT	LocalDateTime	Legacy ISLEM_TARIHI
ISLEM_TARIHI	LocalDateTime	Legacy ISLEM_TARIHI
TALEP_TEL_NUMARA	String	Legacy TALEP_TEL_NUMARA; CLOB / @Lob
TALEP_TC_NUMARA	String	Legacy TALEP_TC_NUMARA; CLOB / @Lob
TALEP_IMEI_NUMARA	String	Legacy TALEP_IMEI_NUMARA; CLOB / @Lob
TALEBE_ISLEM_YAPAN_BIRIM	Long	Legacy TALEBE_ISLEM_YAPAN_BIRIM; FK to ILLER
ASD_TURU	Long	Legacy ASD_TURU; FK to ASD_TURLERI
TALEP_YAZISI	String	Legacy TALEP_YAZISI; CLOB / @Lob
TALEP_TARIHI	LocalDateTime	Legacy TALEP_TARIHI
TALEP_ILGILI_BURO	Long	Legacy TALEP_ILGILI_BURO; FK to BUROLAR
EVRAKNO	String	Legacy EVRAKNO
EVRAK_YETKISI	Long	Convert legacy EVRAK_YETKI string to EVRAK_YETKI_TURLERI ID
EVRAK_SAYISI	String	Legacy EVRAK_SAYISI
ADMIN_ONAY	Integer	No legacy source; insert null
TALEP_EDEN_BIRIM	Long	Legacy TALEP_EDEN_BIRIM; preserve numeric value, no FK
TALEP_EDEN_KADRO	Long	Legacy TALEP_EDEN_KADRO; convert numeric string to Long, no FK
TALEP_EDEN_BURO	String	Legacy TALEP_EDEN_BURO
IMHA_EDILDI_MI	Short	No legacy source; insert null
IMHA_TUTANAK_ID	Long	No legacy source; insert null
EVRAK_SAYFA_SAYISI	Integer	No legacy source; insert null

Mapping Rules
Legacy Source	New Target	Rule
ID	ID	Preserve legacy ID
AKTIF	AKTIF_MI	Convert to Boolean
TALEP_EDEN_PERSONELID	EKLEYEN_KULLANICI	Direct map
TALEP_EDEN_PERSONELID	GUNCELLEYEN_KULLANICI	Direct map for one-time migration
ISLEM_TARIHI	CREATED_AT	Direct map for one-time migration
ISLEM_TARIHI	UPDATED_AT	Direct map for one-time migration
ISLEM_TARIHI	ISLEM_TARIHI	Direct map
TALEP_TEL_NUMARA	TALEP_TEL_NUMARA	CLOB to String
TALEP_TC_NUMARA	TALEP_TC_NUMARA	CLOB to String
TALEP_IMEI_NUMARA	TALEP_IMEI_NUMARA	CLOB to String
TALEBE_ISLEM_YAPAN_BIRIM	TALEBE_ISLEM_YAPAN_BIRIM	Convert to Long FK ID
ASD_TURU	ASD_TURU	Convert to Long FK ID
TALEP_YAZISI	TALEP_YAZISI	CLOB to String
TALEP_TARIHI	TALEP_TARIHI	Direct map
TALEP_ILGILI_BURO	TALEP_ILGILI_BURO	Convert to Long FK ID
EVRAKNO	EVRAKNO	Direct map
EVRAK_YETKI	EVRAK_YETKISI	Convert string authority to FK ID
EVRAK_SAYISI	EVRAK_SAYISI	Direct map
TALEP_EDEN_BIRIM	TALEP_EDEN_BIRIM	Convert/preserve as Long, no FK
TALEP_EDEN_KADRO	TALEP_EDEN_KADRO	Convert numeric string to Long, no FK
TALEP_EDEN_BURO	TALEP_EDEN_BURO	Direct map
none	ADMIN_ONAY	Insert null
none	IMHA_EDILDI_MI	Insert null
none	IMHA_TUTANAK_ID	Insert null
none	EVRAK_SAYFA_SAYISI	Insert null

Ignored Legacy Columns
Legacy Column	Reason
TALEP_MAKAM_AD	Not used in new project
Important Notes

EVRAK_YETKISI is complicated and must be discussed again before implementation.

The legacy project stores document authority as a string in EVRAK_YETKI.

The new project stores document authority as an FK-like ID in EVRAK_YETKISI.

Open Questions
Confirm exact conversion rule for AKTIF to Boolean.
Confirm exact mapping from legacy EVRAK_YETKI string values to EVRAK_YETKI_TURLERI.ID.
Confirm whether TALEP_EDEN_KADRO always contains numeric string values.
Confirm how to handle invalid numeric strings in TALEP_EDEN_KADRO.
Confirm whether null legacy EVRAK_YETKI should become null.

8. OP_FORMU
   Legacy Table

Table: OP_FORMU

Legacy Column	DB Type	Notes
ID	NUMBER(19,2)	ID
AKTIF	VARCHAR2(255)	Active/status source
ACIKLAMA	CLOB	Description
EVRAK_YETKI	VARCHAR2	Legacy string authority value
EVRAKNO	VARCHAR2(255)	Document number
ISLEM_TARIHI	TIMESTAMP(6)	Operation timestamp
KADRO	VARCHAR2(255)	Not migrated
KONUSU	VARCHAR2(255)	Subject
MAKAM	VARCHAR2(255)	Not migrated
OP_ILGILI_BURO	NUMBER(10)	FK-like value to BUROLAR
OP_NO	VARCHAR2(255)	Not migrated
P_KODU	VARCHAR2(255)	P code
PERSONEL_ID	VARCHAR2(255)	Creator/updater source
SONUC	CLOB	Result
TALEP_EDEN_BIRIM	NUMBER(10)	New field is Long, no FK
TALEP_EDEN_BIRIMSTR	VARCHAR2(255)	Legacy-only field
TALEP_EDEN_BURO	VARCHAR2(255)	Preserved as String
TALEP_EDEN_KADRO	VARCHAR2(255)	New field is Long, no FK
TALEP_TARIHI	TIMESTAMP(6)	Request date
TALEP_IL	NUMBER(19,2)	FK-like value to ILLER
New Table / Entity

Table/entity: OP_FORMU

BaseEntityNew fields are inherited.

New Column	Java Type	Source
ID	Long	Legacy ID
AKTIF_MI	Boolean	Legacy AKTIF
EKLEYEN_KULLANICI	String	Legacy PERSONEL_ID
GUNCELLEYEN_KULLANICI	String	Legacy PERSONEL_ID
CREATED_AT	LocalDateTime	Legacy ISLEM_TARIHI
UPDATED_AT	LocalDateTime	Legacy ISLEM_TARIHI
ACIKLAMA	String	Legacy ACIKLAMA; CLOB / @Lob if needed
EVRAKNO	String	Legacy EVRAKNO
ISLEM_TARIHI	LocalDateTime	Legacy ISLEM_TARIHI
KONUSU	String	Legacy KONUSU
OP_ILGILI_BURO	Long	Legacy OP_ILGILI_BURO; FK to BUROLAR
P_KODU	String	Legacy P_KODU
SONUC	String	Legacy SONUC; CLOB / @Lob
TALEP_EDEN_BIRIM	Long	Legacy TALEP_EDEN_BIRIM; preserve numeric value, no FK
TALEP_EDEN_BURO	String	Legacy TALEP_EDEN_BURO
TALEP_EDEN_KADRO	Long	Legacy TALEP_EDEN_KADRO; convert numeric string to Long, no FK
TALEP_TARIHI	LocalDateTime	Legacy TALEP_TARIHI
TALEP_IL	Long	Legacy TALEP_IL; FK to ILLER
ADMIN_ONAY	Integer	No legacy source; insert null
EVRAK_YETKISI	Long	Convert legacy EVRAK_YETKI string to EVRAK_YETKI_TURLERI ID
IMHA_EDILDI_MI	Short	No legacy source; insert null
IMHA_TUTANAK_ID	Long	No legacy source; insert null
EVRAK_SAYFA_SAYISI	Integer	No legacy source; insert null

Mapping Rules
Legacy Source	New Target	Rule
ID	ID	Preserve legacy ID
AKTIF	AKTIF_MI	Convert to Boolean
PERSONEL_ID	EKLEYEN_KULLANICI	Direct map
PERSONEL_ID	GUNCELLEYEN_KULLANICI	Direct map for one-time migration
ISLEM_TARIHI	CREATED_AT	Direct map for one-time migration
ISLEM_TARIHI	UPDATED_AT	Direct map for one-time migration
ACIKLAMA	ACIKLAMA	CLOB to String
EVRAKNO	EVRAKNO	Direct map
ISLEM_TARIHI	ISLEM_TARIHI	Direct map
KONUSU	KONUSU	Direct map
OP_ILGILI_BURO	OP_ILGILI_BURO	Convert to Long FK ID
P_KODU	P_KODU	Direct map
SONUC	SONUC	CLOB to String
TALEP_EDEN_BIRIM	TALEP_EDEN_BIRIM	Convert/preserve as Long, no FK
TALEP_EDEN_BURO	TALEP_EDEN_BURO	Direct map
TALEP_EDEN_KADRO	TALEP_EDEN_KADRO	Convert numeric string to Long, no FK
TALEP_TARIHI	TALEP_TARIHI	Direct map
TALEP_IL	TALEP_IL	Convert to Long FK ID
EVRAK_YETKI	EVRAK_YETKISI	Convert string authority to FK ID
none	ADMIN_ONAY	Insert null
none	IMHA_EDILDI_MI	Insert null
none	IMHA_TUTANAK_ID	Insert null
none	EVRAK_SAYFA_SAYISI	Insert null
Ignored Legacy Columns
Legacy Column	Reason
KADRO	Not used in new project
MAKAM	Not used in new project
OP_NO	Not used in new project
TALEP_EDEN_BIRIMSTR	Not currently mapped; confirm if needed
Open Questions
Confirm exact conversion rule for AKTIF to Boolean.
Confirm exact mapping from legacy EVRAK_YETKI string values to EVRAK_YETKI_TURLERI.ID.
Confirm whether TALEP_EDEN_KADRO always contains numeric string values.
Confirm whether TALEP_EDEN_BIRIMSTR is intentionally ignored.

9. TUTANAK_FORMU
   Legacy Table

Table: TUTANAK_FORMU

Legacy Column	DB Type	Notes
TUTANAK_ID	NUMBER(19,2)	ID
ISLEM_TARIHI	TIMESTAMP(6)	Operation timestamp
KADRO	VARCHAR2(255)	Not migrated
MAKAM	VARCHAR2(255)	Not migrated
PERSONELID	VARCHAR2(255)	Creator/updater source
TUTANAK_BIRIM	VARCHAR2(20)	FK-like value to ILLER in new project
TUTANAK_BURO	VARCHAR2(1)	Preserved as String
TUTANAK_DIZIN	VARCHAR2(255)	Directory
TUTANAK_SAYI	NUMBER(19)	Maps to IMHA_EDILMIS_EVRAK_SAYISI
TUTANAK_YIL	VARCHAR2(255)	Year
TUTANAK_SAHIP	VARCHAR2(255)	FK-like value to TUTANAK_BIRIM in new project
TUTANAK_CINS	VARCHAR2(255)	Type/kind
New Table / Entity

Table/entity: TUTANAK_FORMU

BaseEntityNew fields are inherited.

New Column	Java Type	Source
TUTANAK_ID	Long	Legacy TUTANAK_ID
AKTIF_MI	Boolean	No legacy source; insert null
EKLEYEN_KULLANICI	String	Legacy PERSONELID
GUNCELLEYEN_KULLANICI	String	Legacy PERSONELID
CREATED_AT	LocalDateTime	Legacy ISLEM_TARIHI
UPDATED_AT	LocalDateTime	Legacy ISLEM_TARIHI
ISLEM_TARIHI	LocalDateTime	Legacy ISLEM_TARIHI
TUTANAK_BIRIM	Long	Legacy TUTANAK_BIRIM; FK to ILLER
TUTANAK_BURO	String	Legacy TUTANAK_BURO
TUTANAK_DIZIN	String	Legacy TUTANAK_DIZIN
TUTANAK_CINS	String	Legacy TUTANAK_CINS
TUTANAK_YIL	String	Legacy TUTANAK_YIL
TUTANAK_SAHIP	Long	Legacy TUTANAK_SAHIP; FK to TUTANAK_BIRIM
IMHA_EDILMIS_EVRAK_SAYISI	Integer	Legacy TUTANAK_SAYI

Mapping Rules
Legacy Source	New Target	Rule
TUTANAK_ID	TUTANAK_ID	Preserve legacy ID
none	AKTIF_MI	Insert null
PERSONELID	EKLEYEN_KULLANICI	Direct map
PERSONELID	GUNCELLEYEN_KULLANICI	Direct map for one-time migration
ISLEM_TARIHI	CREATED_AT	Direct map for one-time migration
ISLEM_TARIHI	UPDATED_AT	Direct map for one-time migration
ISLEM_TARIHI	ISLEM_TARIHI	Direct map
TUTANAK_BIRIM	TUTANAK_BIRIM	Convert to Long FK ID to ILLER
TUTANAK_BURO	TUTANAK_BURO	Direct map
TUTANAK_DIZIN	TUTANAK_DIZIN	Direct map
TUTANAK_CINS	TUTANAK_CINS	Direct map
TUTANAK_YIL	TUTANAK_YIL	Direct map
TUTANAK_SAHIP	TUTANAK_SAHIP	Convert to Long FK ID to TUTANAK_BIRIM
TUTANAK_SAYI	IMHA_EDILMIS_EVRAK_SAYISI	Convert to Integer
Ignored Legacy Columns
Legacy Column	Reason
KADRO	Not used in new project
MAKAM	Not used in new project

Important Notes

TUTANAK_BIRIM in TUTANAK_FORMU is related to ILLER in the new project.

Do not confuse it with the TUTANAK_BIRIM lookup table.

TUTANAK_SAHIP is related to the TUTANAK_BIRIM lookup table in the new project.

The legacy project stored these values as unrelated strings. The new project stores them as related Long IDs.

Open Questions
Confirm whether legacy TUTANAK_BIRIM values are always numeric city IDs.
Confirm whether legacy TUTANAK_SAHIP values are always numeric TUTANAK_BIRIM IDs.
Confirm what to do when these values are not numeric or do not match a migrated lookup record.
Confirm whether AKTIF_MI should really be null or should default to true.

10. YAPILAN_ISLEMLER
    Legacy Table

This table does not exist in the legacy project.

It is added in the new project to make operations manageable/auditable.

Clarified Migration Rule

YAPILAN_ISLEMLER has no legacy source.

No migration will be performed for this table.

No seed will be performed for this table.

No rows should be inserted into this table by this migration app.

This table should remain empty after the legacy data migration.

The new application will populate this table later for future update/request operations.

Do not create migration-specific entities, repositories, mappers, services, writers, seed services, or runner targets for YAPILAN_ISLEMLER in this migration app.

New Table / Entity

Table: YAPILAN_ISLEMLER

BaseEntityNew fields are inherited.

New Column	Java Type	Notes
ID	Long	ID
AKTIF_MI	Boolean	BaseEntityNew
EKLEYEN_KULLANICI	String	BaseEntityNew
GUNCELLEYEN_KULLANICI	String	BaseEntityNew
CREATED_AT	LocalDateTime	BaseEntityNew
UPDATED_AT	LocalDateTime	BaseEntityNew
DURUM	Integer	Status
FORM_TIPI	FormTipi enum	@Enumerated(EnumType.STRING)
ISLEM_TURU	IslemTuru enum	@Enumerated(EnumType.STRING)
KAYIT_ID	Long	Related record ID
NEW_DATA	String	CLOB / @Lob
OLD_DATA	String	CLOB / @Lob
ONAY_TARIHI	LocalDateTime	Approval date
IPTAL_TARIHI	LocalDateTime	Cancellation date
Migration / Seed Rules

No legacy source exists.

No migration will be performed.

No seed will be performed.

No rows should be inserted by this migration app.

This table will remain empty after migration.

The new application will populate it later.

Cross-Table Open Questions
Active / Status Conversion

The following legacy columns map to new AKTIF_MI, but exact value conversion must be confirmed:

Table	Legacy Column	Type
BUROLAR	DURUM	NUMBER
ILLER	AKTIF	CHAR(1)
ASD_TURLERI	DURUM	VARCHAR2(255)
TUTANAK_BIRIM	DURUM	CHAR(1)
CEVAP_FORMU	AKTIF	VARCHAR2(255)
TALEP_FORMU	AKTIF	VARCHAR2(255)
OP_FORMU	AKTIF	VARCHAR2(255)
TUTANAK_FORMU	no source	n/a

Before implementation, inspect sample values with SQL such as:

SELECT AKTIF, COUNT(*)
FROM LEGACY_SCHEMA.TABLE_NAME
GROUP BY AKTIF;

or:

SELECT DURUM, COUNT(*)
FROM LEGACY_SCHEMA.TABLE_NAME
GROUP BY DURUM;
EVRAK_YETKI Conversion

The following legacy form tables contain EVRAK_YETKI as a string:

CEVAP_FORMU
TALEP_FORMU
OP_FORMU

The new project stores this as EVRAK_YETKISI, an FK-like Long ID to EVRAK_YETKI_TURLERI.

Exact mapping is not finalized.

Before implementation, inspect values with:

SELECT EVRAK_YETKI, COUNT(*)
FROM LEGACY_SCHEMA.TABLE_NAME
GROUP BY EVRAK_YETKI;

Then define explicit mapping, for example:

Legacy value A -> ID 1
Legacy value B -> ID 2
Legacy value C -> ID 3
Legacy value D -> ID 4

Do not invent this mapping.

Null Defaults

For columns that do not exist in legacy but exist in new tables, insert null unless a table-specific rule says otherwise.

Examples:

ADMIN_ONAY
IMHA_EDILDI_MI
IMHA_TUTANAK_ID
EVRAK_SAYFA_SAYISI
Validation Checklist

For every migrated table:

Compare row counts.
Compare several records by ID.
Check ID normalization from 19.00 to 19.
Check FK-like numeric values.
Check active/status conversion.
Check base entity fields.
Check CLOB fields.
Check ignored columns are intentionally ignored.
Check new null-only columns are null.
