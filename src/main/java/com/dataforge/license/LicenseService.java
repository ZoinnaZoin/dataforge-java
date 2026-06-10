package com.dataforge.license;
import java.util.List;

public class LicenseService implements ILicenseService {

    private LicenseFactory factory;
    private List<IValidationStrategy> strategies;
    private ILicenseRepository repository;

    public LicenseService() {
        this.repository = new EncryptedJsonLicenseRepository();
    }

    @Override
    public License createLicense(String type, String tenantId) {
        return null;
    }

    @Override
    public boolean validateLicense(String key) {
        return false;
    }

    @Override
    public void revokeLicense(String key) {
        License license = repository.findByKey(key);
        if (license != null) {
            license.setStatus("REVOKED");
            repository.save(license);
        }
    }

    @Override
    public void trackUsage(String key) {
        License license = repository.findByKey(key);
        if (license != null) {
            license.incrementUsage();
            repository.save(license);
        }
    }

    @Override
    public License getLicense(String key) {
        return repository.findByKey(key);
    }
}