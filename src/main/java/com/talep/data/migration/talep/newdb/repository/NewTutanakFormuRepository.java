package com.talep.data.migration.talep.newdb.repository;

import com.talep.data.migration.talep.newdb.entity.TutanakFormuMigrationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NewTutanakFormuRepository extends JpaRepository<TutanakFormuMigrationEntity, Long> {
}
