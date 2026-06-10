package com.dataforge.license;

public interface ILicenseService {
    License createLicense(String type, String tenantId);
    boolean validateLicense(String key);
    void revokeLicense(String key);
    void trackUsage(String key);
    License getLicense(String key);
}