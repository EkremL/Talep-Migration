package com.talep.data.migration.talep.migration.service;

import java.util.List;

import com.talep.data.migration.talep.newdb.entity.PersonnelKadroMigrationEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class KadroMatchResult {

    private String normalizedValue;
    private KadroMatchStatus status;
    private Long matchedKadroId;
    private String matchedKadroAdi;
    private List<Long> duplicateCandidateIds;
    private List<String> duplicateCandidateNames;

    public static KadroMatchResult resolved(
            String normalizedValue,
            KadroMatchStatus status,
            PersonnelKadroMigrationEntity candidate) {
        return new KadroMatchResult(
                normalizedValue,
                status,
                candidate.getId(),
                candidate.getAdi(),
                List.of(),
                List.of()
        );
    }

    public static KadroMatchResult ambiguous(
            String normalizedValue,
            List<PersonnelKadroMigrationEntity> candidates) {
        return new KadroMatchResult(
                normalizedValue,
                KadroMatchStatus.AMBIGUOUS,
                null,
                null,
                candidates.stream().map(PersonnelKadroMigrationEntity::getId).toList(),
                candidates.stream().map(PersonnelKadroMigrationEntity::getAdi).toList()
        );
    }

    public static KadroMatchResult unmatched(String normalizedValue) {
        return new KadroMatchResult(
                normalizedValue,
                KadroMatchStatus.UNMATCHED,
                null,
                null,
                List.of(),
                List.of()
        );
    }
}
