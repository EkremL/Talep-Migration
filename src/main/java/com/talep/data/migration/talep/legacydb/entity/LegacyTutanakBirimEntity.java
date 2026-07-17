package com.talep.data.migration.talep.legacydb.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "TUTANAK_BIRIM")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LegacyTutanakBirimEntity {

    @Id
    @Column(name = "ID")
    private BigDecimal id;

    @Column(name = "BIRIM_ADI")
    private String birimAdi;

    @Column(name = "DURUM")
    private String durum;
}
