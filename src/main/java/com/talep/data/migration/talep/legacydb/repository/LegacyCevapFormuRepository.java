package com.talep.data.migration.talep.legacydb.repository;

import java.math.BigDecimal;
import java.util.List;

import com.talep.data.migration.talep.legacydb.entity.LegacyCevapFormuEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface LegacyCevapFormuRepository extends JpaRepository<LegacyCevapFormuEntity, BigDecimal> {

    Slice<LegacyCevapFormuEntity> findAllByOrderByCevapIdAsc(Pageable pageable);

    @Query(value = "select distinct CEVAP_SICIL_KADRO from CEVAP_FORMU", nativeQuery = true)
    List<String> findDistinctCevapSicilKadroValues();
}
