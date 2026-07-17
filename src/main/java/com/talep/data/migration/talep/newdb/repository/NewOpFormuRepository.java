package com.talep.data.migration.talep.newdb.repository;

import com.talep.data.migration.talep.newdb.entity.OpFormuMigrationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NewOpFormuRepository extends JpaRepository<OpFormuMigrationEntity, Long> {
}
