package com.talep.data.migration.talep.migration.writer;

import java.util.List;

import com.talep.data.migration.talep.newdb.entity.TalepFormuMigrationEntity;
import com.talep.data.migration.talep.newdb.repository.NewTalepFormuRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@ConditionalOnProperty(prefix = "migration", name = "enabled", havingValue = "true")
public class TalepFormuMigrationWriter {

    private final NewTalepFormuRepository newTalepFormuRepository;

    @PersistenceContext(unitName = "new")
    private EntityManager entityManager;

    public TalepFormuMigrationWriter(NewTalepFormuRepository newTalepFormuRepository) {
        this.newTalepFormuRepository = newTalepFormuRepository;
    }

    @Transactional(transactionManager = "newTransactionManager")
    public int writeChunk(List<TalepFormuMigrationEntity> rows) {
        newTalepFormuRepository.saveAll(rows);
        newTalepFormuRepository.flush();
        entityManager.clear();
        return rows.size();
    }
}
