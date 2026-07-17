package com.talep.data.migration.talep.migration.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import com.talep.data.migration.talep.newdb.entity.PersonnelKadroMigrationEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class KadroResolver {

    private static final Locale TURKISH_LOCALE = Locale.forLanguageTag("tr-TR");
    private static final Pattern MULTIPLE_SPACES = Pattern.compile("\\s+");
    private static final String MERKEZ_PREFIX = "MERKEZ ";

    public Map<String, List<PersonnelKadroMigrationEntity>> buildExactLookup(
            List<PersonnelKadroMigrationEntity> personnelKadrolar) {
        Map<String, List<PersonnelKadroMigrationEntity>> lookup = new HashMap<>();
        for (PersonnelKadroMigrationEntity kadro : personnelKadrolar) {
            String normalizedAdi = normalize(kadro.getAdi());
            if (!StringUtils.hasText(normalizedAdi)) {
                continue;
            }
            lookup.computeIfAbsent(normalizedAdi, ignored -> new ArrayList<>()).add(kadro);
        }
        sortCandidates(lookup);
        return lookup;
    }

    public Map<String, List<PersonnelKadroMigrationEntity>> buildMerkezPrefixStrippedLookup(
            List<PersonnelKadroMigrationEntity> personnelKadrolar) {
        Map<String, List<PersonnelKadroMigrationEntity>> lookup = new HashMap<>();
        for (PersonnelKadroMigrationEntity kadro : personnelKadrolar) {
            String normalizedAdi = normalize(kadro.getAdi());
            if (!StringUtils.hasText(normalizedAdi) || !normalizedAdi.startsWith(MERKEZ_PREFIX)) {
                continue;
            }
            String strippedKey = normalizedAdi.substring(MERKEZ_PREFIX.length());
            if (!StringUtils.hasText(strippedKey)) {
                continue;
            }
            lookup.computeIfAbsent(strippedKey, ignored -> new ArrayList<>()).add(kadro);
        }
        sortCandidates(lookup);
        return lookup;
    }

    public KadroMatchResult resolve(
            String legacyKadroValue,
            Map<String, List<PersonnelKadroMigrationEntity>> exactLookup,
            Map<String, List<PersonnelKadroMigrationEntity>> merkezPrefixStrippedLookup) {
        String normalizedLegacyValue = normalize(legacyKadroValue);
        if (!StringUtils.hasText(normalizedLegacyValue)) {
            return KadroMatchResult.unmatched(normalizedLegacyValue);
        }

        List<PersonnelKadroMigrationEntity> exactCandidates = exactLookup.get(normalizedLegacyValue);
        KadroMatchResult exactResult = toMatchResult(
                normalizedLegacyValue,
                KadroMatchStatus.EXACT,
                exactCandidates
        );
        if (exactResult != null) {
            return exactResult;
        }

        List<PersonnelKadroMigrationEntity> strippedCandidates =
                merkezPrefixStrippedLookup.get(normalizedLegacyValue);
        KadroMatchResult strippedResult = toMatchResult(
                normalizedLegacyValue,
                KadroMatchStatus.MERKEZ_PREFIX_STRIPPED,
                strippedCandidates
        );
        if (strippedResult != null) {
            return strippedResult;
        }

        return KadroMatchResult.unmatched(normalizedLegacyValue);
    }

    public String normalize(String value) {
        if (value == null) {
            return null;
        }

        String normalizedValue = value.trim().toUpperCase(TURKISH_LOCALE);
        return MULTIPLE_SPACES.matcher(normalizedValue).replaceAll(" ");
    }

    private KadroMatchResult toMatchResult(
            String normalizedLegacyValue,
            KadroMatchStatus resolvedStatus,
            List<PersonnelKadroMigrationEntity> candidates) {
        if (candidates == null || candidates.isEmpty()) {
            return null;
        }

        if (candidates.size() == 1) {
            return KadroMatchResult.resolved(normalizedLegacyValue, resolvedStatus, candidates.get(0));
        }

        return KadroMatchResult.ambiguous(normalizedLegacyValue, candidates);
    }

    private void sortCandidates(Map<String, List<PersonnelKadroMigrationEntity>> lookup) {
        Comparator<PersonnelKadroMigrationEntity> comparator = Comparator
                .comparing(PersonnelKadroMigrationEntity::getId, Comparator.nullsLast(Long::compareTo))
                .thenComparing(PersonnelKadroMigrationEntity::getAdi, Comparator.nullsLast(String::compareTo));
        lookup.values().forEach(candidates -> candidates.sort(comparator));
    }
}
