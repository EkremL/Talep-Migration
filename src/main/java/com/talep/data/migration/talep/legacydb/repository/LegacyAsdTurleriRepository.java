package com.talep.data.migration.talep.legacydb.repository;

import java.math.BigDecimal;

import com.talep.data.migration.talep.legacydb.entity.LegacyAsdTurleriEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LegacyAsdTurleriRepository extends JpaRepository<LegacyAsdTurleriEntity, BigDecimal> {
}
