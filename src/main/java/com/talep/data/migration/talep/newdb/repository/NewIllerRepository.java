package com.talep.data.migration.talep.newdb.repository;

import com.talep.data.migration.talep.newdb.entity.IllerMigrationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NewIllerRepository extends JpaRepository<IllerMigrationEntity, Long> {
}
