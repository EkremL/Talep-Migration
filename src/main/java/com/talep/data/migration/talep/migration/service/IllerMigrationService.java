package com.talep.data.migration.talep.migration.service;

import java.util.List;

import com.talep.data.migration.talep.legacydb.entity.LegacyIllerEntity;
import com.talep.data.migration.talep.legacydb.repository.LegacyIllerRepository;
import com.talep.data.migration.talep.migration.mapper.IllerMigrationMapper;
import com.talep.data.migration.talep.newdb.entity.IllerMigrationEntity;
import com.talep.data.migration.talep.newdb.repository.NewIllerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@ConditionalOnProperty(prefix = "migration", name = "enabled", havingValue = "true")
public class IllerMigrationService {

    private static final Logger log = LoggerFactory.getLogger(IllerMigrationService.class);

    private final LegacyIllerRepository legacyIllerRepository;
    private final NewIllerRepository newIllerRepository;
    private final IllerMigrationMapper illerMigrationMapper;

    public IllerMigrationService(
            LegacyIllerRepository legacyIllerRepository,
            NewIllerRepository newIllerRepository,
            IllerMigrationMapper illerMigrationMapper) {
        this.legacyIllerRepository = legacyIllerRepository;
        this.newIllerRepository = newIllerRepository;
        this.illerMigrationMapper = illerMigrationMapper;
    }

    @Transactional(transactionManager = "newTransactionManager")
    public void migrate() {
        List<LegacyIllerEntity> legacyRows = legacyIllerRepository.findAll();
        List<IllerMigrationEntity> newRows = legacyRows.stream()
                .map(illerMigrationMapper::toNewEntity)
                .toList();

        newIllerRepository.saveAll(newRows);
        log.info("ILLER migration completed. Migrated row count: {}", newRows.size());
    }
}
