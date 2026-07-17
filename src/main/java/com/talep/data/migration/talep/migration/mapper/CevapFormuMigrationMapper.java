package com.talep.data.migration.talep.migration.mapper;

import com.talep.data.migration.talep.common.OracleNumberConverter;
import com.talep.data.migration.talep.legacydb.entity.LegacyCevapFormuEntity;
import com.talep.data.migration.talep.newdb.entity.CevapFormuMigrationEntity;
import org.springframework.stereotype.Component;

@Component
public class CevapFormuMigrationMapper {

    private final EvrakYetkiConverter evrakYetkiConverter;

    public CevapFormuMigrationMapper(EvrakYetkiConverter evrakYetkiConverter) {
        this.evrakYetkiConverter = evrakYetkiConverter;
    }

    public CevapFormuMigrationEntity toNewEntity(
            LegacyCevapFormuEntity legacyEntity,
            Long cevapSicilKadroId) {
        CevapFormuMigrationEntity newEntity = new CevapFormuMigrationEntity();
        newEntity.setCevapId(OracleNumberConverter.toLongExact(legacyEntity.getCevapId(), "CEVAP_FORMU.CEVAP_ID"));
        newEntity.setAktifMi(convertAktifToAktifMi(legacyEntity.getAktif()));
        newEntity.setEkleyenKullanici(legacyEntity.getCevapPersonelId());
        newEntity.setGuncelleyenKullanici(legacyEntity.getCevapPersonelId());
        newEntity.setCreatedAt(legacyEntity.getIslemTarihi());
        newEntity.setUpdatedAt(legacyEntity.getIslemTarihi());
        newEntity.setIslemTarihi(legacyEntity.getIslemTarihi());
        newEntity.setCevapIlgiliBuroId(OracleNumberConverter.toLongExact(
                legacyEntity.getCevapIlgiliBuro(),
                "CEVAP_FORMU.CEVAP_ILGILI_BURO"
        ));
        newEntity.setCevapTarihi(legacyEntity.getCevapTarihi());
        newEntity.setCevapSicilKadroId(cevapSicilKadroId);
        newEntity.setCevapVerenIlId(OracleNumberConverter.toIlIdWithGenelKurumMapping(
                legacyEntity.getCevapVerenIl(),
                "CEVAP_FORMU.CEVAP_VEREN_IL"
        ));
        newEntity.setTalepId(OracleNumberConverter.toLongExact(legacyEntity.getTalepId(), "CEVAP_FORMU.TALEP_ID"));
        newEntity.setCevapEvrakNo(legacyEntity.getCevapEvrakNo());
        newEntity.setCevapTelNumara(legacyEntity.getCevapTelNumara());
        newEntity.setCevapTcNumara(legacyEntity.getCevapTcNumara());
        newEntity.setCevapImeiNumara(legacyEntity.getCevapImeiNumara());
        newEntity.setCevapYazisi(legacyEntity.getCevapYazisi());
        newEntity.setAdminOnay(null);
        newEntity.setEvrakYetkisiId(evrakYetkiConverter.convertToYetkiTuruId(legacyEntity.getEvrakYetki()));
        newEntity.setImhaEdildiMi(null);
        newEntity.setImhaTutanakId(null);
        newEntity.setEvrakSayfaSayisi(null);
        return newEntity;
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

        throw new IllegalArgumentException("Unexpected CEVAP_FORMU.AKTIF value: " + aktif);
    }
}
