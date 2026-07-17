package com.talep.data.migration.talep.migration.service;

import java.util.List;

import com.talep.data.migration.talep.legacydb.entity.LegacyTutanakBirimEntity;
import com.talep.data.migration.talep.legacydb.repository.LegacyTutanakBirimRepository;
import com.talep.data.migration.talep.migration.mapper.TutanakBirimMigrationMapper;
import com.talep.data.migration.talep.newdb.entity.TutanakBirimMigrationEntity;
import com.talep.data.migration.talep.newdb.repository.NewTutanakBirimRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@ConditionalOnProperty(prefix = "migration", name = "enabled", havingValue = "true")
public class TutanakBirimMigrationService {

    private static final Logger log = LoggerFactory.getLogger(TutanakBirimMigrationService.class);

    private final LegacyTutanakBirimRepository legacyTutanakBirimRepository;
    private final NewTutanakBirimRepository newTutanakBirimRepository;
    private final TutanakBirimMigrationMapper tutanakBirimMigrationMapper;

    public TutanakBirimMigrationService(
            LegacyTutanakBirimRepository legacyTutanakBirimRepository,
            NewTutanakBirimRepository newTutanakBirimRepository,
            TutanakBirimMigrationMapper tutanakBirimMigrationMapper) {
        this.legacyTutanakBirimRepository = legacyTutanakBirimRepository;
        this.newTutanakBirimRepository = newTutanakBirimRepository;
        this.tutanakBirimMigrationMapper = tutanakBirimMigrationMapper;
    }

    @Transactional(transactionManager = "newTransactionManager")
    public void migrate() {
        List<LegacyTutanakBirimEntity> legacyRows = legacyTutanakBirimRepository.findAll();
        List<TutanakBirimMigrationEntity> newRows = legacyRows.stream()
                .map(tutanakBirimMigrationMapper::toNewEntity)
                .toList();

        newTutanakBirimRepository.saveAll(newRows);
        log.info("TUTANAK_BIRIM migration completed. Migrated row count: {}", newRows.size());
    }
}
