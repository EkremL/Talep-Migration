package com.talep.data.migration.talep.newdb.repository;

import com.talep.data.migration.talep.newdb.entity.TutanakBirimMigrationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NewTutanakBirimRepository extends JpaRepository<TutanakBirimMigrationEntity, Long> {
}
