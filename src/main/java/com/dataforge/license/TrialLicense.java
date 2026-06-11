package com.dataforge.license;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * TrialLicense - Licence d'essai.
 * 10 traitements/jour, 1 seul CSV (matches), filtrage basique
 */
public final class TrialLicense extends License {

    private int maxUsage;
    private LocalDate lastResetDate;

    public TrialLicense() { }

    public TrialLicense(final String key, final String tenantId, final LocalDate expiresAt) {
        super(key, tenantId, expiresAt);
        this.maxUsage       = 10;
        this.lastResetDate  = LocalDate.now();
    }

    @Override
    public List<String> getFeatures() {
        return Arrays.asList(
            "FILTER_BY_YEAR",
            "ACCESS_MATCHES_CSV"
        );
    }

    public int getMaxUsage()                        {
        return maxUsage;
    }
    public LocalDate getLastResetDate()             {
        return lastResetDate;
    }
    public void setMaxUsage(final int maxUsage)           {
        this.maxUsage = maxUsage;
    }
    public void setLastResetDate(final LocalDate date)    {
        this.lastResetDate = date;
    }
}
