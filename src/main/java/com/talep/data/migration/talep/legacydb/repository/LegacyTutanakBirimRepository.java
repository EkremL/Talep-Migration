package com.talep.data.migration.talep.legacydb.repository;

import java.math.BigDecimal;

import com.talep.data.migration.talep.legacydb.entity.LegacyTutanakBirimEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LegacyTutanakBirimRepository extends JpaRepository<LegacyTutanakBirimEntity, BigDecimal> {
}
