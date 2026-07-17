package com.talep.data.migration.talep.legacydb.repository;

import java.math.BigDecimal;
import java.util.List;

import com.talep.data.migration.talep.legacydb.entity.LegacyTutanakFormuEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface LegacyTutanakFormuRepository extends JpaRepository<LegacyTutanakFormuEntity, BigDecimal> {

    Slice<LegacyTutanakFormuEntity> findAllByOrderByTutanakIdAsc(Pageable pageable);

    @Query(value = "select distinct KADRO from TUTANAK_FORMU", nativeQuery = true)
    List<String> findDistinctKadroValues();
}
