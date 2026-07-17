package com.talep.data.migration.talep.newdb.repository;

import com.talep.data.migration.talep.newdb.entity.FormBurolarMigrationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NewBurolarRepository extends JpaRepository<FormBurolarMigrationEntity, Long> {
}
