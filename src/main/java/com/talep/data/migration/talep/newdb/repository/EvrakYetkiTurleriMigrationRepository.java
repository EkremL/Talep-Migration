package com.talep.data.migration.talep.newdb.repository;

import com.talep.data.migration.talep.newdb.entity.EvrakYetkiTurleriMigrationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EvrakYetkiTurleriMigrationRepository
        extends JpaRepository<EvrakYetkiTurleriMigrationEntity, Long> {
}
