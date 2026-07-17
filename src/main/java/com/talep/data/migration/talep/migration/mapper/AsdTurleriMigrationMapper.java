package com.talep.data.migration.talep.migration.mapper;

import java.time.LocalDateTime;

import com.talep.data.migration.talep.common.OracleNumberConverter;
import com.talep.data.migration.talep.legacydb.entity.LegacyAsdTurleriEntity;
import com.talep.data.migration.talep.newdb.entity.AsdTurleriMigrationEntity;
import org.springframework.stereotype.Component;

@Component
public class AsdTurleriMigrationMapper {

    public AsdTurleriMigrationEntity toNewEntity(LegacyAsdTurleriEntity legacyEntity) {
        AsdTurleriMigrationEntity newEntity = new AsdTurleriMigrationEntity();
        newEntity.setId(OracleNumberConverter.toLongExact(legacyEntity.getId(), "ASD_TURLERI.ID"));
        newEntity.setTurAdi(legacyEntity.getTurAdi());
        newEntity.setTurBuroid(legacyEntity.getTurBuroid());
        newEntity.setAktifMi(convertDurumToAktifMi(legacyEntity.getDurum()));
        newEntity.setEkleyenKullanici("MIGRATION");
        newEntity.setGuncelleyenKullanici(null);
        newEntity.setCreatedAt(LocalDateTime.now());
        newEntity.setUpdatedAt(null);
        return newEntity;
    }

    public Boolean convertDurumToAktifMi(String durum) {
        if (durum == null || durum.isBlank()) {
            return null;
        }

        String normalizedDurum = durum.trim();
        if ("1".equals(normalizedDurum)) {
            return true;
        }
        if ("0".equals(normalizedDurum)) {
            return false;
        }

        throw new IllegalArgumentException("Unexpected ASD_TURLERI.DURUM value: " + durum);
    }
}
