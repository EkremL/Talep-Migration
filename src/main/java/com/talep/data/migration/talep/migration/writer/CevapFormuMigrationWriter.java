package com.talep.data.migration.talep.migration.writer;

import java.util.List;

import com.talep.data.migration.talep.newdb.entity.CevapFormuMigrationEntity;
import com.talep.data.migration.talep.newdb.repository.NewCevapFormuRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@ConditionalOnProperty(prefix = "migration", name = "enabled", havingValue = "true")
public class CevapFormuMigrationWriter {

    private final NewCevapFormuRepository newCevapFormuRepository;

    @PersistenceContext(unitName = "new")
    private EntityManager entityManager;

    public CevapFormuMigrationWriter(NewCevapFormuRepository newCevapFormuRepository) {
        this.newCevapFormuRepository = newCevapFormuRepository;
    }

    @Transactional(transactionManager = "newTransactionManager")
    public int writeChunk(List<CevapFormuMigrationEntity> rows) {
        newCevapFormuRepository.saveAll(rows);
        newCevapFormuRepository.flush();
        entityManager.clear();
        return rows.size();
    }
}
