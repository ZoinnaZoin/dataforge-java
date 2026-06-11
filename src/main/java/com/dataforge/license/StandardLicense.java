package com.dataforge.license;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * StandardLicense - Licence standard.
 * Acces aux 2 CSV (matches + scorers), filtres combines, top scorers
 */
public final class StandardLicense extends License {

    public StandardLicense() { }

    public StandardLicense(final String key, final String tenantId, final LocalDate expiresAt) {
        super(key, tenantId, expiresAt);
    }

    @Override
    public List<String> getFeatures() {
        return Arrays.asList(
            "FILTER_BY_YEAR",
            "FILTER_COMBINED",
            "ACCESS_MATCHES_CSV",
            "ACCESS_SCORERS_CSV",
            "VIEW_TOP_SCORERS"
        );
    }
}
