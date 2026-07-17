package com.talep.data.migration.talep.newdb.repository;

import com.talep.data.migration.talep.newdb.entity.AsdTurleriMigrationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NewAsdTurleriRepository extends JpaRepository<AsdTurleriMigrationEntity, Long> {
}
