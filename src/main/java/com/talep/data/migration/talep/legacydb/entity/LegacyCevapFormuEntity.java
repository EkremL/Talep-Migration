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
@Table(name = "CEVAP_FORMU")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LegacyCevapFormuEntity {

    @Id
    @Column(name = "CEVAP_ID")
    private BigDecimal cevapId;

    @Column(name = "AKTIF")
    private String aktif;

    @Column(name = "CEVAP_EVRAKNO")
    private String cevapEvrakNo;

    @Column(name = "CEVAP_ILGILI_BURO")
    private BigDecimal cevapIlgiliBuro;

    @Column(name = "CEVAP_PERSONELID")
    private String cevapPersonelId;

    @Column(name = "CEVAP_SICIL_KADRO")
    private String cevapSicilKadro;

    @Column(name = "CEVAP_TARIHI")
    private LocalDateTime cevapTarihi;

    @Lob
    @Column(name = "CEVAP_YAZISI")
    private String cevapYazisi;

    @Column(name = "ISLEM_TARIHI")
    private LocalDateTime islemTarihi;

    @Column(name = "CEVAP_VEREN_IL")
    private BigDecimal cevapVerenIl;

    @Column(name = "TALEP_ID")
    private BigDecimal talepId;

    @Lob
    @Column(name = "CEVAP_TEL_NUMARA")
    private String cevapTelNumara;

    @Lob
    @Column(name = "CEVAP_TC_NUMARA")
    private String cevapTcNumara;

    @Lob
    @Column(name = "CEVAP_IMEI_NUMARA")
    private String cevapImeiNumara;

    @Column(name = "EVRAK_YETKI")
    private String evrakYetki;
}
