package com.talep.data.migration.talep.migration.mapper;

import java.math.BigDecimal;

import com.talep.data.migration.talep.common.OracleNumberConverter;
import com.talep.data.migration.talep.legacydb.entity.LegacyTutanakFormuEntity;
import com.talep.data.migration.talep.newdb.entity.TutanakFormuMigrationEntity;
import org.springframework.stereotype.Component;

@Component
public class TutanakFormuMigrationMapper {

    public TutanakFormuMigrationEntity toNewEntity(
            LegacyTutanakFormuEntity legacyEntity,
            Long kadroId) {
        TutanakFormuMigrationEntity newEntity = new TutanakFormuMigrationEntity();
        newEntity.setTutanakId(OracleNumberConverter.toLongExact(
                legacyEntity.getTutanakId(),
                "TUTANAK_FORMU.TUTANAK_ID"
        ));
        newEntity.setAktifMi(null);
        newEntity.setEkleyenKullanici(legacyEntity.getPersonelId());
        newEntity.setGuncelleyenKullanici(legacyEntity.getPersonelId());
        newEntity.setCreatedAt(legacyEntity.getIslemTarihi());
        newEntity.setUpdatedAt(legacyEntity.getIslemTarihi());
        newEntity.setIslemTarihi(legacyEntity.getIslemTarihi());
        newEntity.setKadroId(kadroId);
        newEntity.setTutanakBirimId(convertNumericStringToIlId(
                legacyEntity.getTutanakBirim(),
                "TUTANAK_BIRIM"
        ));
        newEntity.setTutanakBuro(legacyEntity.getTutanakBuro());
        newEntity.setTutanakDizin(legacyEntity.getTutanakDizin());
        newEntity.setTutanakCins(legacyEntity.getTutanakCins());
        newEntity.setTutanakYil(legacyEntity.getTutanakYil());
        newEntity.setTutanakSahipId(convertNumericStringToLong(
                legacyEntity.getTutanakSahip(),
                "TUTANAK_SAHIP"
        ));
        newEntity.setImhaEdilmisEvrakSayisi(convertWholeNumberToInteger(
                legacyEntity.getTutanakSayi(),
                "TUTANAK_SAYI"
        ));
        return newEntity;
    }

    private Long convertNumericStringToLong(String value, String columnName) {
        if (value == null || value.isBlank()) {
            return null;
        }

        String normalizedValue = value.trim();
        try {
            return new BigDecimal(normalizedValue).stripTrailingZeros().longValueExact();
        } catch (NumberFormatException | ArithmeticException ex) {
            throw new IllegalArgumentException(
                    "Expected numeric whole-number value for TUTANAK_FORMU." + columnName + " but got: " + value,
                    ex
            );
        }
    }

    private Long convertNumericStringToIlId(String value, String columnName) {
        return OracleNumberConverter.mapIlIdWithGenelKurumMapping(convertNumericStringToLong(value, columnName));
    }

    private Integer convertWholeNumberToInteger(BigDecimal value, String columnName) {
        if (value == null) {
            return null;
        }

        try {
            return value.stripTrailingZeros().intValueExact();
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException(
                    "Expected whole-number Integer value for TUTANAK_FORMU." + columnName + " but got: " + value,
                    ex
            );
        }
    }
}
