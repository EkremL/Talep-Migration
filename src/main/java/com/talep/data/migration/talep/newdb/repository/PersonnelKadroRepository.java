package com.talep.data.migration.talep.newdb.repository;

import com.talep.data.migration.talep.newdb.entity.PersonnelKadroMigrationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonnelKadroRepository extends JpaRepository<PersonnelKadroMigrationEntity, Long> {
}
