package com.dataforge.license;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * PremiumLicense - Licence premium
 * Acces aux 3 CSV, agregations cross-CSV, batch processing
 */
public class PremiumLicense extends License {

    public PremiumLicense() {}

    public PremiumLicense(String key, String tenantId, LocalDate expiresAt) {
        super(key, tenantId, expiresAt);
    }

    @Override
    public List<String> getFeatures() {
        return Arrays.asList(
            "FILTER_BY_YEAR",
            "FILTER_COMBINED",
            "ACCESS_MATCHES_CSV",
            "ACCESS_SCORERS_CSV",
            "ACCESS_EDITIONS_CSV",
            "VIEW_TOP_SCORERS",
            "CROSS_CSV_AGGREGATION",
            "BATCH_PROCESSING"
        );
    }
}
