package com.talep.data.migration.talep.migration.writer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

import com.talep.data.migration.talep.migration.service.KadroValidationReportRow;
import org.springframework.stereotype.Component;

@Component
public class KadroValidationReportWriter {

    private static final Path REPORT_PATH = Path.of("target", "migration-reports", "kadro-validation-report.csv");
    private static final String NULL_DISPLAY_VALUE = "<NULL>";

    public Path writeReport(List<KadroValidationReportRow> rows) {
        try {
            Files.createDirectories(REPORT_PATH.getParent());
            Files.write(REPORT_PATH, toCsvLines(rows), StandardCharsets.UTF_8);
            return REPORT_PATH;
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to write kadro validation report to " + REPORT_PATH, ex);
        }
    }

    private List<String> toCsvLines(List<KadroValidationReportRow> rows) {
        List<String> lines = rows.stream()
                .map(this::toCsvLine)
                .collect(Collectors.toCollection(java.util.ArrayList::new));
        lines.add(0, String.join(",",
                "source_table",
                "source_field_name",
                "old_string_value",
                "normalized_value",
                "match_status",
                "matched_t_kadro_id",
                "matched_t_kadro_adi",
                "duplicate_candidate_ids",
                "duplicate_candidate_names"
        ));
        return lines;
    }

    private String toCsvLine(KadroValidationReportRow row) {
        return String.join(",",
                csv(row.getSourceTable()),
                csv(row.getSourceFieldName()),
                csv(nullableValue(row.getOldStringValue())),
                csv(nullableValue(row.getNormalizedValue())),
                csv(row.getMatchStatus().name()),
                csv(row.getMatchedKadroId() == null ? "" : row.getMatchedKadroId().toString()),
                csv(row.getMatchedKadroAdi()),
                csv(joinLongs(row.getDuplicateCandidateIds())),
                csv(joinStrings(row.getDuplicateCandidateNames()))
        );
    }

    private String nullableValue(String value) {
        return value == null ? NULL_DISPLAY_VALUE : value;
    }

    private String joinLongs(List<Long> values) {
        if (values == null || values.isEmpty()) {
            return "";
        }
        return values.stream()
                .map(String::valueOf)
                .collect(Collectors.joining("|"));
    }

    private String joinStrings(List<String> values) {
        if (values == null || values.isEmpty()) {
            return "";
        }
        return values.stream()
                .map(this::nullableValue)
                .collect(Collectors.joining("|"));
    }

    private String csv(String value) {
        String safeValue = value == null ? "" : value;
        return "\"" + safeValue.replace("\"", "\"\"") + "\"";
    }
}
