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
@Table(name = "OP_FORMU")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OpFormuMigrationEntity extends BaseEntityNew {

    @Id
    @Column(name = "ID")
    private Long id;

    @Lob
    @Column(name = "ACIKLAMA")
    private String aciklama;

    @Column(name = "EVRAKNO")
    private String evrakNo;

    @Column(name = "ISLEM_TARIHI")
    private LocalDateTime islemTarihi;

    @Column(name = "KONUSU")
    private String konusu;

    @Column(name = "OP_ILGILI_BURO")
    private Long opIlgiliBuroId;

    @Column(name = "P_KODU")
    private String pKodu;

    @Lob
    @Column(name = "SONUC")
    private String sonuc;

    @Column(name = "TALEP_EDEN_BIRIM")
    private Long talepEdenBirim;

    @Column(name = "TALEP_EDEN_BURO")
    private String talepEdenBuro;

    @Column(name = "KADRO_ID")
    private Long kadroId;

    @Column(name = "TALEP_EDEN_KADRO")
    private Long talepEdenKadro;

    @Column(name = "TALEP_TARIHI")
    private LocalDateTime talepTarihi;

    @Column(name = "TALEP_IL")
    private Long talepIlId;

    @Column(name = "ADMIN_ONAY")
    private Integer adminOnay;

    @Column(name = "I_EVRAK_YETKISI")
    private Long evrakYetkisiId;

    @Column(name = "IMHA_EDILDI_MI")
    private Short imhaEdildiMi;

    @Column(name = "IMHA_TUTANAK_ID")
    private Long imhaTutanakId;

    @Column(name = "EVRAK_SAYFA_SAYISI")
    private Integer evrakSayfaSayisi;
}
