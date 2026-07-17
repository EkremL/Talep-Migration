package com.talep.data.migration.talep.newdb.entity;

import java.time.LocalDateTime;

import com.talep.data.migration.talep.newdb.entity.base.BaseEntityNew;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "TALEP_FORMU")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TalepFormuMigrationEntity extends BaseEntityNew {

    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name = "ISLEM_TARIHI")
    private LocalDateTime islemTarihi;

    @Lob
    @Column(name = "TALEP_TEL_NUMARA")
    private String talepTelNumara;

    @Lob
    @Column(name = "TALEP_TC_NUMARA")
    private String talepTcNumara;

    @Lob
    @Column(name = "TALEP_IMEI_NUMARA")
    private String talepImeiNumara;

    @Column(name = "TALEBE_ISLEM_YAPAN_BIRIM")
    private Long talebeIslemYapanBirimId;

    @Column(name = "ASD_TURU")
    private Long asdTuruId;

    @Lob
    @Column(name = "TALEP_YAZISI")
    private String talepYazisi;

    @Column(name = "TALEP_TARIHI")
    private LocalDateTime talepTarihi;

    @Column(name = "TALEP_ILGILI_BURO")
    private Long talepIlgiliBuroId;

    @Column(name = "EVRAKNO")
    private String evrakNo;

    @Column(name = "I_EVRAK_YETKISI")
    private Long evrakYetkisiId;

    @Column(name = "EVRAK_SAYISI")
    private String evrakSayisi;

    @Column(name = "ADMIN_ONAY")
    private Integer adminOnay;

    @Column(name = "TALEP_EDEN_BIRIM")
    private Long talepEdenBirim;

    @Column(name = "TALEP_SICIL_KADRO_ID")
    private Long talepSicilKadroId;

    @Column(name = "TALEP_EDEN_KADRO")
    private Long talepEdenKadro;

    @Column(name = "TALEP_EDEN_BURO")
    private String talepEdenBuro;

    @Column(name = "IMHA_EDILDI_MI")
    private Short imhaEdildiMi;

    @Column(name = "IMHA_TUTANAK_ID")
    private Long imhaTutanakId;

    @Column(name = "EVRAK_SAYFA_SAYISI")
    private Integer evrakSayfaSayisi;
}
