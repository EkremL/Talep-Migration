package com.talep.data.migration.talep.migration.service;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.talep.data.migration.talep.legacydb.repository.LegacyCevapFormuRepository;
import com.talep.data.migration.talep.legacydb.repository.LegacyOpFormuRepository;
import com.talep.data.migration.talep.legacydb.repository.LegacyTalepFormuRepository;
import com.talep.data.migration.talep.legacydb.repository.LegacyTutanakFormuRepository;
import com.talep.data.migration.talep.migration.writer.KadroValidationReportWriter;
import com.talep.data.migration.talep.newdb.entity.PersonnelKadroMigrationEntity;
import com.talep.data.migration.talep.newdb.repository.PersonnelKadroRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@ConditionalOnProperty(prefix = "migration", name = "enabled", havingValue = "true")
public class KadroValidationService {

    private static final Logger log = LoggerFactory.getLogger(KadroValidationService.class);

    private final PersonnelKadroRepository personnelKadroRepository;
    private final LegacyTalepFormuRepository legacyTalepFormuRepository;
    private final LegacyCevapFormuRepository legacyCevapFormuRepository;
    private final LegacyOpFormuRepository legacyOpFormuRepository;
    private final LegacyTutanakFormuRepository legacyTutanakFormuRepository;
    private final KadroResolver kadroResolver;
    private final KadroValidationReportWriter reportWriter;
    private volatile Map<String, List<PersonnelKadroMigrationEntity>> validatedExactLookup;
    private volatile Map<String, List<PersonnelKadroMigrationEntity>> validatedMerkezPrefixStrippedLookup;

    public KadroValidationService(
            PersonnelKadroRepository personnelKadroRepository,
            LegacyTalepFormuRepository legacyTalepFormuRepository,
            LegacyCevapFormuRepository legacyCevapFormuRepository,
            LegacyOpFormuRepository legacyOpFormuRepository,
            LegacyTutanakFormuRepository legacyTutanakFormuRepository,
            KadroResolver kadroResolver,
            KadroValidationReportWriter reportWriter) {
        this.personnelKadroRepository = personnelKadroRepository;
        this.legacyTalepFormuRepository = legacyTalepFormuRepository;
        this.legacyCevapFormuRepository = legacyCevapFormuRepository;
        this.legacyOpFormuRepository = legacyOpFormuRepository;
        this.legacyTutanakFormuRepository = legacyTutanakFormuRepository;
        this.kadroResolver = kadroResolver;
        this.reportWriter = reportWriter;
    }

    public synchronized void validate() {
        validatedExactLookup = null;
        validatedMerkezPrefixStrippedLookup = null;

        List<PersonnelKadroMigrationEntity> personnelKadrolar = personnelKadroRepository.findAll();
        Map<String, List<PersonnelKadroMigrationEntity>> exactLookup =
                kadroResolver.buildExactLookup(personnelKadrolar);
        Map<String, List<PersonnelKadroMigrationEntity>> merkezPrefixStrippedLookup =
                kadroResolver.buildMerkezPrefixStrippedLookup(personnelKadrolar);

        List<KadroValidationReportRow> reportRows = new ArrayList<>();
        addReportRows(
                reportRows,
                "TALEP_FORMU",
                "TALEP_SICIL_KADRO",
                legacyTalepFormuRepository.findDistinctTalepSicilKadroValues(),
                exactLookup,
                merkezPrefixStrippedLookup
        );
        addReportRows(
                reportRows,
                "CEVAP_FORMU",
                "CEVAP_SICIL_KADRO",
                legacyCevapFormuRepository.findDistinctCevapSicilKadroValues(),
                exactLookup,
                merkezPrefixStrippedLookup
        );
        addReportRows(
                reportRows,
                "OP_FORMU",
                "KADRO",
                legacyOpFormuRepository.findDistinctKadroValues(),
                exactLookup,
                merkezPrefixStrippedLookup
        );
        addReportRows(
                reportRows,
                "TUTANAK_FORMU",
                "KADRO",
                legacyTutanakFormuRepository.findDistinctKadroValues(),
                exactLookup,
                merkezPrefixStrippedLookup
        );

        Path reportPath = reportWriter.writeReport(reportRows);
        logSummary(reportRows, personnelKadrolar.size(), reportPath);
        failIfInvalid(reportRows, reportPath);

        validatedExactLookup = exactLookup;
        validatedMerkezPrefixStrippedLookup = merkezPrefixStrippedLookup;
    }

    public synchronized void validateTalepFormuKadro() {
        validateForMigration(
                "TALEP_FORMU",
                "TALEP_SICIL_KADRO",
                legacyTalepFormuRepository.findDistinctTalepSicilKadroValues()
        );
    }

    public synchronized void validateCevapFormuKadro() {
        validateForMigration(
                "CEVAP_FORMU",
                "CEVAP_SICIL_KADRO",
                legacyCevapFormuRepository.findDistinctCevapSicilKadroValues()
        );
    }

    public synchronized void validateOpFormuKadro() {
        validateForMigration(
                "OP_FORMU",
                "KADRO",
                legacyOpFormuRepository.findDistinctKadroValues()
        );
    }

    public synchronized void validateTutanakFormuKadro() {
        validateForMigration(
                "TUTANAK_FORMU",
                "KADRO",
                legacyTutanakFormuRepository.findDistinctKadroValues()
        );
    }

    public Long resolveValidatedKadroId(String legacyValue, String sourceFieldName) {
        Map<String, List<PersonnelKadroMigrationEntity>> exactLookup = validatedExactLookup;
        Map<String, List<PersonnelKadroMigrationEntity>> merkezPrefixStrippedLookup =
                validatedMerkezPrefixStrippedLookup;
        if (exactLookup == null || merkezPrefixStrippedLookup == null) {
            throw new IllegalStateException(
                    "Kadro validation must complete successfully before resolving " + sourceFieldName + "."
            );
        }

        KadroMatchResult result = kadroResolver.resolve(
                legacyValue,
                exactLookup,
                merkezPrefixStrippedLookup
        );
        if (result.getStatus() == KadroMatchStatus.EXACT
                || result.getStatus() == KadroMatchStatus.MERKEZ_PREFIX_STRIPPED) {
            return result.getMatchedKadroId();
        }

        throw new IllegalStateException(
                "Validated kadro value could not be resolved for " + sourceFieldName
                        + ". value=" + legacyValue + ", status=" + result.getStatus()
        );
    }

    private void addReportRows(
            List<KadroValidationReportRow> reportRows,
            String sourceTable,
            String sourceFieldName,
            List<String> legacyValues,
            Map<String, List<PersonnelKadroMigrationEntity>> exactLookup,
            Map<String, List<PersonnelKadroMigrationEntity>> merkezPrefixStrippedLookup) {
        for (String legacyValue : legacyValues) {
            KadroMatchResult result = kadroResolver.resolve(legacyValue, exactLookup, merkezPrefixStrippedLookup);
            reportRows.add(new KadroValidationReportRow(
                    sourceTable,
                    sourceFieldName,
                    legacyValue,
                    result.getNormalizedValue(),
                    result.getStatus(),
                    result.getMatchedKadroId(),
                    result.getMatchedKadroAdi(),
                    result.getDuplicateCandidateIds(),
                    result.getDuplicateCandidateNames()
            ));
        }
    }

    private void validateForMigration(
            String sourceTable,
            String sourceFieldName,
            List<String> legacyValues) {
        validatedExactLookup = null;
        validatedMerkezPrefixStrippedLookup = null;

        List<PersonnelKadroMigrationEntity> personnelKadrolar = personnelKadroRepository.findAll();
        Map<String, List<PersonnelKadroMigrationEntity>> exactLookup =
                kadroResolver.buildExactLookup(personnelKadrolar);
        Map<String, List<PersonnelKadroMigrationEntity>> merkezPrefixStrippedLookup =
                kadroResolver.buildMerkezPrefixStrippedLookup(personnelKadrolar);

        List<KadroValidationReportRow> reportRows = new ArrayList<>();
        addReportRows(
                reportRows,
                sourceTable,
                sourceFieldName,
                legacyValues,
                exactLookup,
                merkezPrefixStrippedLookup
        );
        failIfInvalidForMigration(reportRows, sourceTable, sourceFieldName);

        validatedExactLookup = exactLookup;
        validatedMerkezPrefixStrippedLookup = merkezPrefixStrippedLookup;

        log.info(
                "Kadro migration pre-validation completed successfully. source={}.{}, personnelKadros={}, "
                        + "distinctLegacyValues={}, exact={}, merkezPrefixStripped={}",
                sourceTable,
                sourceFieldName,
                personnelKadrolar.size(),
                reportRows.size(),
                countByStatus(reportRows, KadroMatchStatus.EXACT),
                countByStatus(reportRows, KadroMatchStatus.MERKEZ_PREFIX_STRIPPED)
        );
    }

    private void failIfInvalidForMigration(
            List<KadroValidationReportRow> reportRows,
            String sourceTable,
            String sourceFieldName) {
        long ambiguousCount = countByStatus(reportRows, KadroMatchStatus.AMBIGUOUS);
        long unmatchedCount = reportRows.stream()
                .filter(row -> row.getMatchStatus() == KadroMatchStatus.UNMATCHED)
                .filter(row -> !isBlankOrNull(row.getOldStringValue()))
                .count();
        long invalidBlankOrNullCount = reportRows.stream()
                .filter(row -> isBlankOrNull(row.getOldStringValue()))
                .count();

        if (ambiguousCount > 0 || unmatchedCount > 0 || invalidBlankOrNullCount > 0) {
            throw new IllegalStateException(
                    "Kadro migration pre-validation failed for " + sourceTable + "." + sourceFieldName
                            + ". ambiguous=" + ambiguousCount
                            + ", unmatched=" + unmatchedCount
                            + ", invalidBlankOrNull=" + invalidBlankOrNullCount
            );
        }
    }

    private void logSummary(List<KadroValidationReportRow> reportRows, int personnelKadroCount, Path reportPath) {
        long exactCount = countByStatus(reportRows, KadroMatchStatus.EXACT);
        long merkezPrefixStrippedCount = countByStatus(reportRows, KadroMatchStatus.MERKEZ_PREFIX_STRIPPED);
        long ambiguousCount = countByStatus(reportRows, KadroMatchStatus.AMBIGUOUS);
        long unmatchedCount = reportRows.stream()
                .filter(row -> row.getMatchStatus() == KadroMatchStatus.UNMATCHED)
                .filter(row -> !isBlankOrNull(row.getOldStringValue()))
                .count();
        long invalidBlankOrNullCount = reportRows.stream()
                .filter(row -> isBlankOrNull(row.getOldStringValue()))
                .count();

        log.info(
                "Kadro validation summary: personnelKadros={}, distinctLegacyValues={}, exact={}, "
                        + "merkezPrefixStripped={}, ambiguous={}, unmatched={}, invalidBlankOrNull={}, report={}",
                personnelKadroCount,
                reportRows.size(),
                exactCount,
                merkezPrefixStrippedCount,
                ambiguousCount,
                unmatchedCount,
                invalidBlankOrNullCount,
                reportPath
        );
    }

    private void failIfInvalid(List<KadroValidationReportRow> reportRows, Path reportPath) {
        long ambiguousCount = countByStatus(reportRows, KadroMatchStatus.AMBIGUOUS);
        long unmatchedCount = reportRows.stream()
                .filter(row -> row.getMatchStatus() == KadroMatchStatus.UNMATCHED)
                .filter(row -> !isBlankOrNull(row.getOldStringValue()))
                .count();
        long invalidBlankOrNullCount = reportRows.stream()
                .filter(row -> isBlankOrNull(row.getOldStringValue()))
                .count();

        if (ambiguousCount > 0 || unmatchedCount > 0 || invalidBlankOrNullCount > 0) {
            throw new IllegalStateException(
                    "Kadro validation failed. ambiguous=" + ambiguousCount
                            + ", unmatched=" + unmatchedCount
                            + ", invalidBlankOrNull=" + invalidBlankOrNullCount
                            + ". Report: " + reportPath
            );
        }

        log.info("Kadro validation completed successfully. All legacy cadre values resolved.");
    }

    private long countByStatus(List<KadroValidationReportRow> reportRows, KadroMatchStatus status) {
        return reportRows.stream()
                .filter(row -> row.getMatchStatus() == status)
                .count();
    }

    private boolean isBlankOrNull(String value) {
        return !StringUtils.hasText(value);
    }
}
