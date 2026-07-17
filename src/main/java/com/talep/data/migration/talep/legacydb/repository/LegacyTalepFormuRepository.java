package com.talep.data.migration.talep.legacydb.repository;

import java.math.BigDecimal;
import java.util.List;

import com.talep.data.migration.talep.legacydb.entity.LegacyTalepFormuEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface LegacyTalepFormuRepository extends JpaRepository<LegacyTalepFormuEntity, BigDecimal> {

    Slice<LegacyTalepFormuEntity> findAllByOrderByIdAsc(Pageable pageable);

    @Query(value = "select distinct TALEP_SICIL_KADRO from TALEP_FORMU", nativeQuery = true)
    List<String> findDistinctTalepSicilKadroValues();
}
