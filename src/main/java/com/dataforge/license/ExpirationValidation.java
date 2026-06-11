package com.dataforge.license;

import java.time.LocalDate;

/**
 * ExpirationValidation - Strategy Pattern.
 * Verifie que la licence n'est pas expiree
 */
public final class ExpirationValidation implements IValidationStrategy {

    @Override
    public boolean isValid(final License license) {
        // Verifie que la licence est ACTIVE
        if (!"ACTIVE".equals(license.getStatus())) {
            return false;
        }

        // Verifie que la date d'expiration n'est pas depassee
        if (license.getExpiresAt() == null) {
            return false;
        }

        return !license.getExpiresAt().isBefore(LocalDate.now());
    }
}
