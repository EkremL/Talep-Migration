package com.talep.data.migration.talep.legacydb.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "TUTANAK_FORMU")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LegacyTutanakFormuEntity {

    @Id
    @Column(name = "TUTANAK_ID")
    private BigDecimal tutanakId;

    @Column(name = "ISLEM_TARIHI")
    private LocalDateTime islemTarihi;

    @Column(name = "KADRO")
    private String kadro;

    @Column(name = "PERSONELID")
    private String personelId;

    @Column(name = "TUTANAK_BIRIM")
    private String tutanakBirim;

    @Column(name = "TUTANAK_BURO")
    private String tutanakBuro;

    @Column(name = "TUTANAK_DIZIN")
    private String tutanakDizin;

    @Column(name = "TUTANAK_SAYI")
    private BigDecimal tutanakSayi;

    @Column(name = "TUTANAK_YIL")
    private String tutanakYil;

    @Column(name = "TUTANAK_SAHIP")
    private String tutanakSahip;

    @Column(name = "TUTANAK_CINS")
    private String tutanakCins;
}
