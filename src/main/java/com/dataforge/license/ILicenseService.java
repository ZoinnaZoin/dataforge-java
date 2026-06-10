package com.dataforge.license;

/**
 * ILicenseService - Interface du service de gestion des licences
 */
public interface ILicenseService {
    License createLicense(String type, String tenantId);
    void activateLicense(String key);
    boolean validateLicense(String key);
    void revokeLicense(String key);
    void trackUsage(String key);
    License getLicense(String key);
    License getLicenseByTenantId(String tenantId);
}