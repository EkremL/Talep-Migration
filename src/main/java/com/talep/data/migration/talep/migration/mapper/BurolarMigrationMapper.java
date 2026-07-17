package com.talep.data.migration.talep.migration.mapper;

import java.time.LocalDateTime;

import com.talep.data.migration.talep.common.OracleNumberConverter;
import com.talep.data.migration.talep.legacydb.entity.LegacyBurolarEntity;
import com.talep.data.migration.talep.newdb.entity.FormBurolarMigrationEntity;
import org.springframework.stereotype.Component;

@Component
public class BurolarMigrationMapper {

    public FormBurolarMigrationEntity toNewEntity(LegacyBurolarEntity legacyEntity) {
        FormBurolarMigrationEntity newEntity = new FormBurolarMigrationEntity();
        newEntity.setId(OracleNumberConverter.toLongExact(legacyEntity.getId(), "BUROLAR.ID"));
        newEntity.setName(legacyEntity.getName());
        newEntity.setAktifMi(convertDurumToAktifMi(legacyEntity.getDurum()));
        newEntity.setEkleyenKullanici("MIGRATION");
        newEntity.setGuncelleyenKullanici(null);
        newEntity.setCreatedAt(LocalDateTime.now());
        newEntity.setUpdatedAt(null);
        return newEntity;
    }

    public Boolean convertDurumToAktifMi(Integer durum) {
        if (durum == null) {
            return null;
        }
        if (Integer.valueOf(1).equals(durum)) {
            return true;
        }
        if (Integer.valueOf(0).equals(durum)) {
            return false;
        }
        throw new IllegalArgumentException("Unexpected BUROLAR.DURUM value: " + durum);
    }
}
