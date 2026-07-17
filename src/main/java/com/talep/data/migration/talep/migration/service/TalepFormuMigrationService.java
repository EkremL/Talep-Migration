package com.talep.data.migration.talep.migration.service;

import java.util.List;

import com.talep.data.migration.talep.legacydb.entity.LegacyTalepFormuEntity;
import com.talep.data.migration.talep.legacydb.repository.LegacyTalepFormuRepository;
import com.talep.data.migration.talep.migration.mapper.TalepFormuMigrationMapper;
import com.talep.data.migration.talep.migration.runner.MigrationProperties;
import com.talep.data.migration.talep.migration.writer.TalepFormuMigrationWriter;
import com.talep.data.migration.talep.newdb.entity.TalepFormuMigrationEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "migration", name = "enabled", havingValue = "true")
public class TalepFormuMigrationService {

    private static final Logger log = LoggerFactory.getLogger(TalepFormuMigrationService.class);
    private static final int DEFAULT_CHUNK_SIZE = 500;

    private final LegacyTalepFormuRepository legacyTalepFormuRepository;
    private final TalepFormuMigrationMapper talepFormuMigrationMapper;
    private final KadroValidationService kadroValidationService;
    private final TalepFormuMigrationWriter talepFormuMigrationWriter;
    private final MigrationProperties migrationProperties;

    public TalepFormuMigrationService(
            LegacyTalepFormuRepository legacyTalepFormuRepository,
            TalepFormuMigrationMapper talepFormuMigrationMapper,
            KadroValidationService kadroValidationService,
            TalepFormuMigrationWriter talepFormuMigrationWriter,
            MigrationProperties migrationProperties) {
        this.legacyTalepFormuRepository = legacyTalepFormuRepository;
        this.talepFormuMigrationMapper = talepFormuMigrationMapper;
        this.kadroValidationService = kadroValidationService;
        this.talepFormuMigrationWriter = talepFormuMigrationWriter;
        this.migrationProperties = migrationProperties;
    }

    public void migrate() {
        kadroValidationService.validateTalepFormuKadro();

        int chunkSize = resolveChunkSize();
        int pageNumber = 0;
        long totalMigrated = 0;

        while (true) {
            Pageable pageable = PageRequest.of(pageNumber, chunkSize);
            Slice<LegacyTalepFormuEntity> legacyChunk =
                    legacyTalepFormuRepository.findAllByOrderByIdAsc(pageable);

            if (!legacyChunk.hasContent()) {
                log.info("TALEP_FORMU migration completed. Migrated row count: {}", totalMigrated);
                return;
            }

            List<TalepFormuMigrationEntity> newRows = legacyChunk.getContent().stream()
                    .map(legacyEntity -> talepFormuMigrationMapper.toNewEntity(
                            legacyEntity,
                            kadroValidationService.resolveValidatedKadroId(
                                    legacyEntity.getTalepSicilKadro(),
                                    "TALEP_FORMU.TALEP_SICIL_KADRO"
                            )
                    ))
                    .toList();

            int writtenCount = talepFormuMigrationWriter.writeChunk(newRows);
            totalMigrated += writtenCount;

            log.info(
                    "TALEP_FORMU migration chunk completed. Chunk: {}, written row count: {}, "
                            + "total migrated row count: {}, has next chunk: {}",
                    pageNumber + 1,
                    writtenCount,
                    totalMigrated,
                    legacyChunk.hasNext()
            );

            if (!legacyChunk.hasNext()) {
                log.info("TALEP_FORMU migration completed. Migrated row count: {}", totalMigrated);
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
