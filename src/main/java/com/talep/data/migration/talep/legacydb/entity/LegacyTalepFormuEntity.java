package com.talep.data.migration.talep.legacydb.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
public class LegacyTalepFormuEntity {

    @Id
    @Column(name = "ID")
    private BigDecimal id;

    @Column(name = "AKTIF")
    private String aktif;

    @Column(name = "EVRAK_SAYISI")
    private String evrakSayisi;

    @Column(name = "EVRAK_YETKI")
    private String evrakYetki;

    @Column(name = "EVRAKNO")
    private String evrakNo;

    @Column(name = "ISLEM_TARIHI")
    private LocalDateTime islemTarihi;

    @Column(name = "TALEP_EDEN_BIRIM")
    private BigDecimal talepEdenBirim;

    @Column(name = "TALEP_EDEN_BURO")
    private String talepEdenBuro;

    @Column(name = "TALEP_SICIL_KADRO")
    private String talepSicilKadro;

    @Column(name = "TALEP_EDEN_KADRO")
    private String talepEdenKadro;

    @Column(name = "TALEP_EDEN_PERSONELID")
    private String talepEdenPersonelId;

    @Column(name = "TALEP_ILGILI_BURO")
    private BigDecimal talepIlgiliBuro;

    @Column(name = "TALEP_TARIHI")
    private LocalDateTime talepTarihi;

    @Lob
    @Column(name = "TALEP_YAZISI")
    private String talepYazisi;

    @Column(name = "ASD_TURU")
    private BigDecimal asdTuru;

    @Column(name = "TALEBE_ISLEM_YAPAN_BIRIM")
    private BigDecimal talebeIslemYapanBirim;

    @Lob
    @Column(name = "TALEP_TEL_NUMARA")
    private String talepTelNumara;

    @Lob
    @Column(name = "TALEP_TC_NUMARA")
    private String talepTcNumara;

    @Lob
    @Column(name = "TALEP_IMEI_NUMARA")
    private String talepImeiNumara;
}
