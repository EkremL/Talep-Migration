package com.talep.data.migration.talep.migration.service;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class KadroValidationReportRow {

    private String sourceTable;
    private String sourceFieldName;
    private String oldStringValue;
    private String normalizedValue;
    private KadroMatchStatus matchStatus;
    private Long matchedKadroId;
    private String matchedKadroAdi;
    private List<Long> duplicateCandidateIds;
    private List<String> duplicateCandidateNames;
}
