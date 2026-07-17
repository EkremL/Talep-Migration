package com.talep.data.migration.talep.migration.service;

import java.util.List;

import com.talep.data.migration.talep.legacydb.entity.LegacyAsdTurleriEntity;
import com.talep.data.migration.talep.legacydb.repository.LegacyAsdTurleriRepository;
import com.talep.data.migration.talep.migration.mapper.AsdTurleriMigrationMapper;
import com.talep.data.migration.talep.newdb.entity.AsdTurleriMigrationEntity;
import com.talep.data.migration.talep.newdb.repository.NewAsdTurleriRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@ConditionalOnProperty(prefix = "migration", name = "enabled", havingValue = "true")
public class AsdTurleriMigrationService {

    private static final Logger log = LoggerFactory.getLogger(AsdTurleriMigrationService.class);

    private final LegacyAsdTurleriRepository legacyAsdTurleriRepository;
    private final NewAsdTurleriRepository newAsdTurleriRepository;
    private final AsdTurleriMigrationMapper asdTurleriMigrationMapper;

    public AsdTurleriMigrationService(
            LegacyAsdTurleriRepository legacyAsdTurleriRepository,
            NewAsdTurleriRepository newAsdTurleriRepository,
            AsdTurleriMigrationMapper asdTurleriMigrationMapper) {
        this.legacyAsdTurleriRepository = legacyAsdTurleriRepository;
        this.newAsdTurleriRepository = newAsdTurleriRepository;
        this.asdTurleriMigrationMapper = asdTurleriMigrationMapper;
    }

    @Transactional(transactionManager = "newTransactionManager")
    public void migrate() {
        List<LegacyAsdTurleriEntity> legacyRows = legacyAsdTurleriRepository.findAll();
        List<AsdTurleriMigrationEntity> newRows = legacyRows.stream()
                .map(asdTurleriMigrationMapper::toNewEntity)
                .toList();

        newAsdTurleriRepository.saveAll(newRows);
        log.info("ASD_TURLERI migration completed. Migrated row count: {}", newRows.size());
    }
}
