package com.talep.data.migration.talep.migration.mapper;

import java.time.LocalDateTime;

import com.talep.data.migration.talep.common.OracleNumberConverter;
import com.talep.data.migration.talep.legacydb.entity.LegacyTutanakBirimEntity;
import com.talep.data.migration.talep.newdb.entity.TutanakBirimMigrationEntity;
import org.springframework.stereotype.Component;

@Component
public class TutanakBirimMigrationMapper {

    public TutanakBirimMigrationEntity toNewEntity(LegacyTutanakBirimEntity legacyEntity) {
        TutanakBirimMigrationEntity newEntity = new TutanakBirimMigrationEntity();
        newEntity.setId(OracleNumberConverter.toLongExact(legacyEntity.getId(), "TUTANAK_BIRIM.ID"));
        newEntity.setBirimAdi(legacyEntity.getBirimAdi());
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

        throw new IllegalArgumentException("Unexpected TUTANAK_BIRIM.DURUM value: " + durum);
    }
}
