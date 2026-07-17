package com.talep.data.migration.talep.migration.service;

import java.util.List;

import com.talep.data.migration.talep.legacydb.entity.LegacyTutanakFormuEntity;
import com.talep.data.migration.talep.legacydb.repository.LegacyTutanakFormuRepository;
import com.talep.data.migration.talep.migration.mapper.TutanakFormuMigrationMapper;
import com.talep.data.migration.talep.migration.runner.MigrationProperties;
import com.talep.data.migration.talep.migration.writer.TutanakFormuMigrationWriter;
import com.talep.data.migration.talep.newdb.entity.TutanakFormuMigrationEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "migration", name = "enabled", havingValue = "true")
public class TutanakFormuMigrationService {

    private static final Logger log = LoggerFactory.getLogger(TutanakFormuMigrationService.class);
    private static final int DEFAULT_CHUNK_SIZE = 500;

    private final LegacyTutanakFormuRepository legacyTutanakFormuRepository;
    private final TutanakFormuMigrationMapper tutanakFormuMigrationMapper;
    private final KadroValidationService kadroValidationService;
    private final TutanakFormuMigrationWriter tutanakFormuMigrationWriter;
    private final MigrationProperties migrationProperties;

    public TutanakFormuMigrationService(
            LegacyTutanakFormuRepository legacyTutanakFormuRepository,
            TutanakFormuMigrationMapper tutanakFormuMigrationMapper,
            KadroValidationService kadroValidationService,
            TutanakFormuMigrationWriter tutanakFormuMigrationWriter,
            MigrationProperties migrationProperties) {
        this.legacyTutanakFormuRepository = legacyTutanakFormuRepository;
        this.tutanakFormuMigrationMapper = tutanakFormuMigrationMapper;
        this.kadroValidationService = kadroValidationService;
        this.tutanakFormuMigrationWriter = tutanakFormuMigrationWriter;
        this.migrationProperties = migrationProperties;
    }

    public void migrate() {
        kadroValidationService.validateTutanakFormuKadro();

        int chunkSize = resolveChunkSize();
        int pageNumber = 0;
        long totalMigrated = 0;

        while (true) {
            Pageable pageable = PageRequest.of(pageNumber, chunkSize);
            Slice<LegacyTutanakFormuEntity> legacyChunk =
                    legacyTutanakFormuRepository.findAllByOrderByTutanakIdAsc(pageable);

            if (!legacyChunk.hasContent()) {
                log.info("TUTANAK_FORMU migration completed. Migrated row count: {}", totalMigrated);
                return;
            }

            List<TutanakFormuMigrationEntity> newRows = legacyChunk.getContent().stream()
                    .map(legacyEntity -> tutanakFormuMigrationMapper.toNewEntity(
                            legacyEntity,
                            kadroValidationService.resolveValidatedKadroId(
                                    legacyEntity.getKadro(),
                                    "TUTANAK_FORMU.KADRO"
                            )
                    ))
                    .toList();

            int writtenCount = tutanakFormuMigrationWriter.writeChunk(newRows);
            totalMigrated += writtenCount;

            log.info(
                    "TUTANAK_FORMU migration chunk completed. Chunk: {}, written row count: {}, "
                            + "total migrated row count: {}, has next chunk: {}",
                    pageNumber + 1,
                    writtenCount,
                    totalMigrated,
                    legacyChunk.hasNext()
            );

            if (!legacyChunk.hasNext()) {
                log.info("TUTANAK_FORMU migration completed. Migrated row count: {}", totalMigrated);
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
