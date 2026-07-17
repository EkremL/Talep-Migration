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
@Table(name = "BUROLAR")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LegacyBurolarEntity {

    @Id
    @Column(name = "ID")
    private BigDecimal id;

    @Column(name = "NAME")
    private String name;

    @Column(name = "DURUM")
    private Integer durum;
}
