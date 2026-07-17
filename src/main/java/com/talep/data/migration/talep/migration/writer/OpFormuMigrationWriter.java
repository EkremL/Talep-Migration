package com.talep.data.migration.talep.migration.writer;

import java.util.List;

import com.talep.data.migration.talep.newdb.entity.OpFormuMigrationEntity;
import com.talep.data.migration.talep.newdb.repository.NewOpFormuRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@ConditionalOnProperty(prefix = "migration", name = "enabled", havingValue = "true")
public class OpFormuMigrationWriter {

    private final NewOpFormuRepository newOpFormuRepository;

    @PersistenceContext(unitName = "new")
    private EntityManager entityManager;

    public OpFormuMigrationWriter(NewOpFormuRepository newOpFormuRepository) {
        this.newOpFormuRepository = newOpFormuRepository;
    }

    @Transactional(transactionManager = "newTransactionManager")
    public int writeChunk(List<OpFormuMigrationEntity> rows) {
        newOpFormuRepository.saveAll(rows);
        newOpFormuRepository.flush();
        entityManager.clear();
        return rows.size();
    }
}
