package com.talep.data.migration.talep.newdb.repository;

import com.talep.data.migration.talep.newdb.entity.CevapFormuMigrationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NewCevapFormuRepository extends JpaRepository<CevapFormuMigrationEntity, Long> {
}
