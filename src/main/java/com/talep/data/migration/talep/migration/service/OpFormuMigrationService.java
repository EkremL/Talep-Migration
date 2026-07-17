package com.talep.data.migration.talep.migration.service;

import java.util.List;

import com.talep.data.migration.talep.legacydb.entity.LegacyOpFormuEntity;
import com.talep.data.migration.talep.legacydb.repository.LegacyOpFormuRepository;
import com.talep.data.migration.talep.migration.mapper.OpFormuMigrationMapper;
import com.talep.data.migration.talep.migration.runner.MigrationProperties;
import com.talep.data.migration.talep.migration.writer.OpFormuMigrationWriter;
import com.talep.data.migration.talep.newdb.entity.OpFormuMigrationEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "migration", name = "enabled", havingValue = "true")
public class OpFormuMigrationService {

    private static final Logger log = LoggerFactory.getLogger(OpFormuMigrationService.class);
    private static final int DEFAULT_CHUNK_SIZE = 500;

    private final LegacyOpFormuRepository legacyOpFormuRepository;
    private final OpFormuMigrationMapper opFormuMigrationMapper;
    private final KadroValidationService kadroValidationService;
    private final OpFormuMigrationWriter opFormuMigrationWriter;
    private final MigrationProperties migrationProperties;

    public OpFormuMigrationService(
            LegacyOpFormuRepository legacyOpFormuRepository,
            OpFormuMigrationMapper opFormuMigrationMapper,
            KadroValidationService kadroValidationService,
            OpFormuMigrationWriter opFormuMigrationWriter,
            MigrationProperties migrationProperties) {
        this.legacyOpFormuRepository = legacyOpFormuRepository;
        this.opFormuMigrationMapper = opFormuMigrationMapper;
        this.kadroValidationService = kadroValidationService;
        this.opFormuMigrationWriter = opFormuMigrationWriter;
        this.migrationProperties = migrationProperties;
    }

    public void migrate() {
        kadroValidationService.validateOpFormuKadro();

        int chunkSize = resolveChunkSize();
        int pageNumber = 0;
        long totalMigrated = 0;

        while (true) {
            Pageable pageable = PageRequest.of(pageNumber, chunkSize);
            Slice<LegacyOpFormuEntity> legacyChunk = legacyOpFormuRepository.findAllByOrderByIdAsc(pageable);

            if (!legacyChunk.hasContent()) {
                log.info("OP_FORMU migration completed. Migrated row count: {}", totalMigrated);
                return;
            }

            List<OpFormuMigrationEntity> newRows = legacyChunk.getContent().stream()
                    .map(legacyEntity -> opFormuMigrationMapper.toNewEntity(
                            legacyEntity,
                            kadroValidationService.resolveValidatedKadroId(
                                    legacyEntity.getKadro(),
                                    "OP_FORMU.KADRO"
                            )
                    ))
                    .toList();

            int writtenCount = opFormuMigrationWriter.writeChunk(newRows);
            totalMigrated += writtenCount;

            log.info(
                    "OP_FORMU migration chunk completed. Chunk: {}, written row count: {}, "
                            + "total migrated row count: {}, has next chunk: {}",
                    pageNumber + 1,
                    writtenCount,
                    totalMigrated,
                    legacyChunk.hasNext()
            );

            if (!legacyChunk.hasNext()) {
                log.info("OP_FORMU migration completed. Migrated row count: {}", totalMigrated);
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
