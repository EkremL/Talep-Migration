package com.talep.data.migration.talep.newdb.repository;

import com.talep.data.migration.talep.newdb.entity.TalepFormuMigrationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NewTalepFormuRepository extends JpaRepository<TalepFormuMigrationEntity, Long> {
}
