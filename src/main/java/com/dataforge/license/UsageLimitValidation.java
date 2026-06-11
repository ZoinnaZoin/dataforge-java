package com.dataforge.license;

import java.time.LocalDate;

/**
 * UsageLimitValidation - Strategy Pattern.
 * Verifie la limite journaliere pour les licences Trial (10/jour)
 * Reset automatique si nouveau jour
 */
public final class UsageLimitValidation implements IValidationStrategy {

    @Override
    public boolean isValid(final License license) {
        // La limite ne s'applique qu'au Trial
        if (!(license instanceof TrialLicense trial)) {
            return true;
        }

        // Reset du compteur si nouveau jour
        if (trial.getLastResetDate() == null
            ||
                !trial.getLastResetDate().equals(LocalDate.now())) {
            trial.setUsageCount(0);
            trial.setLastResetDate(LocalDate.now());
        }

        // Verifie que la limite n'est pas atteinte
        return trial.getUsageCount() < trial.getMaxUsage();
    }
}
