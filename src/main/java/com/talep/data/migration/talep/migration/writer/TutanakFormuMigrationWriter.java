package com.talep.data.migration.talep.migration.writer;

import java.util.List;

import com.talep.data.migration.talep.newdb.entity.TutanakFormuMigrationEntity;
import com.talep.data.migration.talep.newdb.repository.NewTutanakFormuRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@ConditionalOnProperty(prefix = "migration", name = "enabled", havingValue = "true")
public class TutanakFormuMigrationWriter {

    private final NewTutanakFormuRepository newTutanakFormuRepository;

    @PersistenceContext(unitName = "new")
    private EntityManager entityManager;

    public TutanakFormuMigrationWriter(NewTutanakFormuRepository newTutanakFormuRepository) {
        this.newTutanakFormuRepository = newTutanakFormuRepository;
    }

    @Transactional(transactionManager = "newTransactionManager")
    public int writeChunk(List<TutanakFormuMigrationEntity> rows) {
        newTutanakFormuRepository.saveAll(rows);
        newTutanakFormuRepository.flush();
        entityManager.clear();
        return rows.size();
    }
}
