package com.talep.data.migration.talep.migration.mapper;

import org.springframework.stereotype.Component;

@Component
public class EvrakYetkiConverter {

    public Long convertToYetkiTuruId(String legacyEvrakYetki) {
        if (legacyEvrakYetki == null || legacyEvrakYetki.isBlank()) {
            return null;
        }

        String normalizedEvrakYetki = legacyEvrakYetki.trim();
        if ("0".equals(normalizedEvrakYetki)) {
            return 0L;
        }
        if ("YETKIA".equals(normalizedEvrakYetki)) {
            return 1L;
        }
        if ("YETKIB".equals(normalizedEvrakYetki)) {
            return 2L;
        }
        if ("YETKIC".equals(normalizedEvrakYetki)) {
            return 3L;
        }

        throw new IllegalArgumentException("Unexpected EVRAK_YETKI value: " + legacyEvrakYetki);
    }
}
