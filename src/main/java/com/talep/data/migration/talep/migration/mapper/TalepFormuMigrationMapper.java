package com.talep.data.migration.talep.migration.mapper;

import com.talep.data.migration.talep.common.OracleNumberConverter;
import com.talep.data.migration.talep.legacydb.entity.LegacyTalepFormuEntity;
import com.talep.data.migration.talep.newdb.entity.TalepFormuMigrationEntity;
import org.springframework.stereotype.Component;

@Component
public class TalepFormuMigrationMapper {

    private final EvrakYetkiConverter evrakYetkiConverter;

    public TalepFormuMigrationMapper(EvrakYetkiConverter evrakYetkiConverter) {
        this.evrakYetkiConverter = evrakYetkiConverter;
    }

    public TalepFormuMigrationEntity toNewEntity(
            LegacyTalepFormuEntity legacyEntity,
            Long talepSicilKadroId) {
        TalepFormuMigrationEntity newEntity = new TalepFormuMigrationEntity();
        newEntity.setId(OracleNumberConverter.toLongExact(legacyEntity.getId(), "TALEP_FORMU.ID"));
        newEntity.setAktifMi(convertAktifToAktifMi(legacyEntity.getAktif()));
        newEntity.setEkleyenKullanici(legacyEntity.getTalepEdenPersonelId());
        newEntity.setGuncelleyenKullanici(legacyEntity.getTalepEdenPersonelId());
        newEntity.setCreatedAt(legacyEntity.getIslemTarihi());
        newEntity.setUpdatedAt(legacyEntity.getIslemTarihi());
        newEntity.setIslemTarihi(legacyEntity.getIslemTarihi());
        newEntity.setTalepTelNumara(legacyEntity.getTalepTelNumara());
        newEntity.setTalepTcNumara(legacyEntity.getTalepTcNumara());
        newEntity.setTalepImeiNumara(legacyEntity.getTalepImeiNumara());
        newEntity.setTalebeIslemYapanBirimId(OracleNumberConverter.toIlIdWithGenelKurumMapping(
                legacyEntity.getTalebeIslemYapanBirim(),
                "TALEP_FORMU.TALEBE_ISLEM_YAPAN_BIRIM"
        ));
        newEntity.setAsdTuruId(OracleNumberConverter.toLongExact(
                legacyEntity.getAsdTuru(),
                "TALEP_FORMU.ASD_TURU"
        ));
        newEntity.setTalepYazisi(legacyEntity.getTalepYazisi());
        newEntity.setTalepTarihi(legacyEntity.getTalepTarihi());
        newEntity.setTalepIlgiliBuroId(OracleNumberConverter.toLongExact(
                legacyEntity.getTalepIlgiliBuro(),
                "TALEP_FORMU.TALEP_ILGILI_BURO"
        ));
        newEntity.setEvrakNo(legacyEntity.getEvrakNo());
        newEntity.setEvrakYetkisiId(evrakYetkiConverter.convertToYetkiTuruId(legacyEntity.getEvrakYetki()));
        newEntity.setEvrakSayisi(legacyEntity.getEvrakSayisi());
        newEntity.setAdminOnay(null);
        newEntity.setTalepEdenBirim(OracleNumberConverter.toLongExact(
                legacyEntity.getTalepEdenBirim(),
                "TALEP_FORMU.TALEP_EDEN_BIRIM"
        ));
        newEntity.setTalepSicilKadroId(talepSicilKadroId);
        newEntity.setTalepEdenKadro(OracleNumberConverter.toLongExact(
                legacyEntity.getTalepEdenKadro(),
                "TALEP_FORMU.TALEP_EDEN_KADRO"
        ));
        newEntity.setTalepEdenBuro(legacyEntity.getTalepEdenBuro());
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

        throw new IllegalArgumentException("Unexpected TALEP_FORMU.AKTIF value: " + aktif);
    }

}
