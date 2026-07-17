package com.talep.data.migration.talep.migration.mapper;

import com.talep.data.migration.talep.common.OracleNumberConverter;
import com.talep.data.migration.talep.legacydb.entity.LegacyOpFormuEntity;
import com.talep.data.migration.talep.newdb.entity.OpFormuMigrationEntity;
import org.springframework.stereotype.Component;

@Component
public class OpFormuMigrationMapper {

    private final EvrakYetkiConverter evrakYetkiConverter;

    public OpFormuMigrationMapper(EvrakYetkiConverter evrakYetkiConverter) {
        this.evrakYetkiConverter = evrakYetkiConverter;
    }

    public OpFormuMigrationEntity toNewEntity(
            LegacyOpFormuEntity legacyEntity,
            Long kadroId) {
        OpFormuMigrationEntity newEntity = new OpFormuMigrationEntity();
        newEntity.setId(OracleNumberConverter.toLongExact(legacyEntity.getId(), "OP_FORMU.ID"));
        newEntity.setAktifMi(convertAktifToAktifMi(legacyEntity.getAktif()));
        newEntity.setEkleyenKullanici(legacyEntity.getPersonelId());
        newEntity.setGuncelleyenKullanici(legacyEntity.getPersonelId());
        newEntity.setCreatedAt(legacyEntity.getIslemTarihi());
        newEntity.setUpdatedAt(legacyEntity.getIslemTarihi());
        newEntity.setAciklama(legacyEntity.getAciklama());
        newEntity.setEvrakNo(legacyEntity.getEvrakNo());
        newEntity.setIslemTarihi(legacyEntity.getIslemTarihi());
        newEntity.setKonusu(legacyEntity.getKonusu());
        newEntity.setOpIlgiliBuroId(OracleNumberConverter.toLongExact(
                legacyEntity.getOpIlgiliBuro(),
                "OP_FORMU.OP_ILGILI_BURO"
        ));
        newEntity.setPKodu(legacyEntity.getPKodu());
        newEntity.setSonuc(legacyEntity.getSonuc());
        newEntity.setTalepEdenBirim(OracleNumberConverter.toLongExact(
                legacyEntity.getTalepEdenBirim(),
                "OP_FORMU.TALEP_EDEN_BIRIM"
        ));
        newEntity.setTalepEdenBuro(legacyEntity.getTalepEdenBuro());
        newEntity.setKadroId(kadroId);
        newEntity.setTalepEdenKadro(OracleNumberConverter.toLongExact(
                legacyEntity.getTalepEdenKadro(),
                "OP_FORMU.TALEP_EDEN_KADRO"
        ));
        newEntity.setTalepTarihi(legacyEntity.getTalepTarihi());
        newEntity.setTalepIlId(OracleNumberConverter.toIlIdWithGenelKurumMapping(
                legacyEntity.getTalepIl(),
                "OP_FORMU.TALEP_IL"
        ));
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

        throw new IllegalArgumentException("Unexpected OP_FORMU.AKTIF value: " + aktif);
    }

}
