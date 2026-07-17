package com.talep.data.migration.talep.migration.service;

import java.util.List;

import com.talep.data.migration.talep.legacydb.entity.LegacyCevapFormuEntity;
import com.talep.data.migration.talep.legacydb.repository.LegacyCevapFormuRepository;
import com.talep.data.migration.talep.migration.mapper.CevapFormuMigrationMapper;
import com.talep.data.migration.talep.migration.runner.MigrationProperties;
import com.talep.data.migration.talep.migration.writer.CevapFormuMigrationWriter;
import com.talep.data.migration.talep.newdb.entity.CevapFormuMigrationEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "migration", name = "enabled", havingValue = "true")
public class CevapFormuMigrationService {

    private static final Logger log = LoggerFactory.getLogger(CevapFormuMigrationService.class);
    private static final int DEFAULT_CHUNK_SIZE = 500;

    private final LegacyCevapFormuRepository legacyCevapFormuRepository;
    private final CevapFormuMigrationMapper cevapFormuMigrationMapper;
    private final KadroValidationService kadroValidationService;
    private final CevapFormuMigrationWriter cevapFormuMigrationWriter;
    private final MigrationProperties migrationProperties;

    public CevapFormuMigrationService(
            LegacyCevapFormuRepository legacyCevapFormuRepository,
            CevapFormuMigrationMapper cevapFormuMigrationMapper,
            KadroValidationService kadroValidationService,
            CevapFormuMigrationWriter cevapFormuMigrationWriter,
            MigrationProperties migrationProperties) {
        this.legacyCevapFormuRepository = legacyCevapFormuRepository;
        this.cevapFormuMigrationMapper = cevapFormuMigrationMapper;
        this.kadroValidationService = kadroValidationService;
        this.cevapFormuMigrationWriter = cevapFormuMigrationWriter;
        this.migrationProperties = migrationProperties;
    }

    public void migrate() {
        kadroValidationService.validateCevapFormuKadro();

        int chunkSize = resolveChunkSize();
        int pageNumber = 0;
        long totalMigrated = 0;

        while (true) {
            Pageable pageable = PageRequest.of(pageNumber, chunkSize);
            Slice<LegacyCevapFormuEntity> legacyChunk =
                    legacyCevapFormuRepository.findAllByOrderByCevapIdAsc(pageable);

            if (!legacyChunk.hasContent()) {
                log.info("CEVAP_FORMU migration completed. Migrated row count: {}", totalMigrated);
                return;
            }

            List<CevapFormuMigrationEntity> newRows = legacyChunk.getContent().stream()
                    .map(legacyEntity -> cevapFormuMigrationMapper.toNewEntity(
                            legacyEntity,
                            kadroValidationService.resolveValidatedKadroId(
                                    legacyEntity.getCevapSicilKadro(),
                                    "CEVAP_FORMU.CEVAP_SICIL_KADRO"
                            )
                    ))
                    .toList();

            int writtenCount = cevapFormuMigrationWriter.writeChunk(newRows);
            totalMigrated += writtenCount;

            log.info(
                    "CEVAP_FORMU migration chunk completed. Chunk: {}, written row count: {}, "
                            + "total migrated row count: {}, has next chunk: {}",
                    pageNumber + 1,
                    writtenCount,
                    totalMigrated,
                    legacyChunk.hasNext()
            );

            if (!legacyChunk.hasNext()) {
                log.info("CEVAP_FORMU migration completed. Migrated row count: {}", totalMigrated);
                return;
            }

            pageNumber++;
        }
    }

    private int resolveChunkSize() {
        int chunkSize = migrationProperties.getChunkSize();
        if (chunkSize <= 0) {
            log.warn(
                    "Invalid migration.chunk-size value: {}. Falling back to default chunk size: {}",
                    chunkSize,
                    DEFAULT_CHUNK_SIZE
            );
            return DEFAULT_CHUNK_SIZE;
        }
        return chunkSize;
    }
}
