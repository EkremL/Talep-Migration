package com.talep.data.migration.talep.legacydb.repository;

import java.math.BigDecimal;

import com.talep.data.migration.talep.legacydb.entity.LegacyIllerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LegacyIllerRepository extends JpaRepository<LegacyIllerEntity, BigDecimal> {
}
