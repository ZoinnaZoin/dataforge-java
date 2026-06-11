package com.dataforge.license;

/**
 * ILicenseService - Interface du service de gestion des licences.
 */
public interface ILicenseService {
    License createLicense(final String type, final String tenantId);
    void activateLicense(final String key);
    boolean validateLicense(final String key);
    void revokeLicense(final String key);
    void trackUsage(final String key);
    License getLicense(final String key);
    License getLicenseByTenantId(final String tenantId);
}
