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
@Table(name = "OP_FORMU")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LegacyOpFormuEntity {

    @Id
    @Column(name = "ID")
    private BigDecimal id;

    @Column(name = "AKTIF")
    private String aktif;

    @Lob
    @Column(name = "ACIKLAMA")
    private String aciklama;

    @Column(name = "EVRAK_YETKI")
    private String evrakYetki;

    @Column(name = "EVRAKNO")
    private String evrakNo;

    @Column(name = "ISLEM_TARIHI")
    private LocalDateTime islemTarihi;

    @Column(name = "KADRO")
    private String kadro;

    @Column(name = "TALEP_EDEN_KADRO")
    private String talepEdenKadro;

    @Column(name = "KONUSU")
    private String konusu;

    @Column(name = "OP_ILGILI_BURO")
    private BigDecimal opIlgiliBuro;

    @Column(name = "P_KODU")
    private String pKodu;

    @Column(name = "PERSONEL_ID")
    private String personelId;

    @Lob
    @Column(name = "SONUC")
    private String sonuc;

    @Column(name = "TALEP_EDEN_BIRIM")
    private BigDecimal talepEdenBirim;

    @Column(name = "TALEP_EDEN_BURO")
    private String talepEdenBuro;

    @Column(name = "TALEP_TARIHI")
    private LocalDateTime talepTarihi;

    @Column(name = "TALEP_IL")
    private BigDecimal talepIl;
}
