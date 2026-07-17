package com.talep.data.migration.talep.migration.mapper;

import java.time.LocalDateTime;

import com.talep.data.migration.talep.common.OracleNumberConverter;
import com.talep.data.migration.talep.legacydb.entity.LegacyIllerEntity;
import com.talep.data.migration.talep.newdb.entity.IllerMigrationEntity;
import org.springframework.stereotype.Component;

@Component
public class IllerMigrationMapper {

    private static final long SPECIAL_LEGACY_ID = 82L;
    private static final long SPECIAL_NEW_ID = 0L;
    private static final String SPECIAL_NEW_PLAKA = "0";

    public IllerMigrationEntity toNewEntity(LegacyIllerEntity legacyEntity) {
        Long legacyId = OracleNumberConverter.toLongExact(legacyEntity.getId(), "ILLER.ID");
        IllerMigrationEntity newEntity = new IllerMigrationEntity();
        newEntity.setId(mapId(legacyId));
        newEntity.setIsim(legacyEntity.getIsim());
        newEntity.setPlaka(mapPlaka(legacyId, legacyEntity.getPlaka()));
        newEntity.setAktifMi(convertAktifToAktifMi(legacyEntity.getAktif()));
        newEntity.setEkleyenKullanici("MIGRATION");
        newEntity.setGuncelleyenKullanici(null);
        newEntity.setCreatedAt(LocalDateTime.now());
        newEntity.setUpdatedAt(null);
        return newEntity;
    }

    Long mapId(Long legacyId) {
        if (Long.valueOf(SPECIAL_LEGACY_ID).equals(legacyId)) {
            return SPECIAL_NEW_ID;
        }
        return legacyId;
    }

    String mapPlaka(Long legacyId, String legacyPlaka) {
        if (Long.valueOf(SPECIAL_LEGACY_ID).equals(legacyId)) {
            return SPECIAL_NEW_PLAKA;
        }
        return legacyPlaka;
    }

    public Boolean convertAktifToAktifMi(String aktif) {
        if (aktif == null || aktif.isBlank()) {
            return null;
        }

        String normalizedAktif = aktif.trim();
        if ("1".equals(normalizedAktif)) {
            return true;
        }
        if ("0".equals(normalizedAktif)) {
            return false;
        }

        throw new IllegalArgumentException("Unexpected ILLER.AKTIF value: " + aktif);
    }
}
