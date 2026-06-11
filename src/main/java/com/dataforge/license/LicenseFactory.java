package com.dataforge.license;

import java.time.LocalDate;
import java.util.UUID;

/**
 * LicenseFactory - Factory Pattern.
 * Cree les licences selon le type demande
 */
public final class LicenseFactory {

    /**
     * Cree une licence selon le type.
     * @param type      "TRIAL", "STANDARD" ou "PREMIUM"
     * @param tenantId  identifiant du tenant
     * @return          la licence creee
     */
    public License createLicense(final String type, final String tenantId) {
        // Genere une cle unique pour la licence
        String key = type.toUpperCase() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        switch (type.toUpperCase()) {
            case "TRIAL":
                // Trial : expire dans 30 jours
                return new TrialLicense(key, tenantId, LocalDate.now().plusDays(30));

            case "STANDARD":
                // Standard : expire dans 1 an
                return new StandardLicense(key, tenantId, LocalDate.now().plusYears(1));

            case "PREMIUM":
                // Premium : expire dans 1 an
                return new PremiumLicense(key, tenantId, LocalDate.now().plusYears(1));

            default:
                throw new IllegalArgumentException("Type de licence inconnu : " + type);
        }
    }
}
