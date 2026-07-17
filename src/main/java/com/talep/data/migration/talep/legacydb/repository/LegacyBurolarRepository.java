package com.talep.data.migration.talep.legacydb.repository;

import java.math.BigDecimal;

import com.talep.data.migration.talep.legacydb.entity.LegacyBurolarEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LegacyBurolarRepository extends JpaRepository<LegacyBurolarEntity, BigDecimal> {
}
