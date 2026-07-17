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
@Table(name = "ILLER")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LegacyIllerEntity {

    @Id
    @Column(name = "ID")
    private BigDecimal id;

    @Column(name = "AKTIF")
    private String aktif;

    @Column(name = "BOLGE")
    private String bolge;

    @Column(name = "GRUP")
    private String grup;

    @Column(name = "ISIM")
    private String isim;

    @Column(name = "NUFUS")
    private String nufus;

    @Column(name = "PLAKA")
    private String plaka;
}
