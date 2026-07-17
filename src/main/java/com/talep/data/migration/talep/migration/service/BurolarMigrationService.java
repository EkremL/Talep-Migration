package com.talep.data.migration.talep.migration.service;

import java.util.List;

import com.talep.data.migration.talep.legacydb.entity.LegacyBurolarEntity;
import com.talep.data.migration.talep.legacydb.repository.LegacyBurolarRepository;
import com.talep.data.migration.talep.migration.mapper.BurolarMigrationMapper;
import com.talep.data.migration.talep.newdb.entity.FormBurolarMigrationEntity;
import com.talep.data.migration.talep.newdb.repository.NewBurolarRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@ConditionalOnProperty(prefix = "migration", name = "enabled", havingValue = "true")
public class BurolarMigrationService {

    private static final Logger log = LoggerFactory.getLogger(BurolarMigrationService.class);

    private final LegacyBurolarRepository legacyBurolarRepository;
    private final NewBurolarRepository newBurolarRepository;
    private final BurolarMigrationMapper burolarMigrationMapper;

    public BurolarMigrationService(
            LegacyBurolarRepository legacyBurolarRepository,
            NewBurolarRepository newBurolarRepository,
            BurolarMigrationMapper burolarMigrationMapper) {
        this.legacyBurolarRepository = legacyBurolarRepository;
        this.newBurolarRepository = newBurolarRepository;
        this.burolarMigrationMapper = burolarMigrationMapper;
    }

    @Transactional(transactionManager = "newTransactionManager")
    public void migrate() {
        List<LegacyBurolarEntity> legacyRows = legacyBurolarRepository.findAll();
        List<FormBurolarMigrationEntity> newRows = legacyRows.stream()
                .map(burolarMigrationMapper::toNewEntity)
                .toList();

        newBurolarRepository.saveAll(newRows);
        log.info("BUROLAR migration completed. Migrated row count: {}", newRows.size());
    }
}
