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
@Table(name = "ASD_TURLERI")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LegacyAsdTurleriEntity {

    @Id
    @Column(name = "ID")
    private BigDecimal id;

    @Column(name = "DURUM")
    private String durum;

    @Column(name = "TUR_ADI")
    private String turAdi;

    @Column(name = "TUR_BUROID")
    private Integer turBuroid;
}
