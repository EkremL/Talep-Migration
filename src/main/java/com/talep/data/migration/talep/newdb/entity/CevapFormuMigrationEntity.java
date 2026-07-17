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
@Table(name = "CEVAP_FORMU")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CevapFormuMigrationEntity extends BaseEntityNew {

    @Id
    @Column(name = "CEVAP_ID")
    private Long cevapId;

    @Column(name = "ISLEM_TARIHI")
    private LocalDateTime islemTarihi;

    @Column(name = "CEVAP_ILGILI_BURO")
    private Long cevapIlgiliBuroId;

    @Column(name = "CEVAP_TARIHI")
    private LocalDateTime cevapTarihi;

    @Column(name = "CEVAP_SICIL_KADRO_ID")
    private Long cevapSicilKadroId;

    @Column(name = "CEVAP_VEREN_IL")
    private Long cevapVerenIlId;

    @Column(name = "TALEP_ID")
    private Long talepId;

    @Column(name = "CEVAP_EVRAKNO")
    private String cevapEvrakNo;

    @Lob
    @Column(name = "CEVAP_TEL_NUMARA")
    private String cevapTelNumara;

    @Lob
    @Column(name = "CEVAP_TC_NUMARA")
    private String cevapTcNumara;

    @Lob
    @Column(name = "CEVAP_IMEI_NUMARA")
    private String cevapImeiNumara;

    @Lob
    @Column(name = "CEVAP_YAZISI")
    private String cevapYazisi;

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
