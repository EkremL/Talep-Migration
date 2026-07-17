package com.talep.data.migration.talep.migration.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.talep.data.migration.talep.newdb.entity.EvrakYetkiTurleriMigrationEntity;
import com.talep.data.migration.talep.newdb.repository.EvrakYetkiTurleriMigrationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@ConditionalOnProperty(prefix = "migration", name = "enabled", havingValue = "true")
public class EvrakYetkiTurleriSeedService {

    private static final Logger log = LoggerFactory.getLogger(EvrakYetkiTurleriSeedService.class);

    private final EvrakYetkiTurleriMigrationRepository evrakYetkiTurleriMigrationRepository;

    public EvrakYetkiTurleriSeedService(
            EvrakYetkiTurleriMigrationRepository evrakYetkiTurleriMigrationRepository) {
        this.evrakYetkiTurleriMigrationRepository = evrakYetkiTurleriMigrationRepository;
    }

    @Transactional(transactionManager = "newTransactionManager")
    public void seed() {
        List<EvrakYetkiTurleriMigrationEntity> seedRows = seedRows();
        List<EvrakYetkiTurleriMigrationEntity> rowsToInsert = new ArrayList<>();

        for (EvrakYetkiTurleriMigrationEntity seedRow : seedRows) {
            if (!evrakYetkiTurleriMigrationRepository.existsById(seedRow.getId())) {
                rowsToInsert.add(seedRow);
            }
        }

        evrakYetkiTurleriMigrationRepository.saveAll(rowsToInsert);
        log.info(
                "EVRAK_YETKI_TURLERI seed completed. Inserted row count: {}, skipped existing row count: {}",
                rowsToInsert.size(),
                seedRows.size() - rowsToInsert.size()
        );
    }

    private List<EvrakYetkiTurleriMigrationEntity> seedRows() {
        LocalDateTime migrationTime = LocalDateTime.now();
        return List.of(
                createSeedRow(0L, "0", migrationTime),
                createSeedRow(1L, "YETKIA", migrationTime),
                createSeedRow(2L, "YETKIB", migrationTime),
                createSeedRow(3L, "YETKIC", migrationTime)
        );
    }

    private EvrakYetkiTurleriMigrationEntity createSeedRow(Long id, String yetkiIsmi, LocalDateTime migrationTime) {
        EvrakYetkiTurleriMigrationEntity seedRow = new EvrakYetkiTurleriMigrationEntity();
        seedRow.setId(id);
        seedRow.setYetkiIsmi(yetkiIsmi);
        seedRow.setAktifMi(true);
        seedRow.setEkleyenKullanici("MIGRATION");
        seedRow.setGuncelleyenKullanici(null);
        seedRow.setCreatedAt(migrationTime);
        seedRow.setUpdatedAt(null);
        return seedRow;
    }
}
