package com.dataforge.license;

import java.util.Arrays;
import java.util.List;

/**
 * LicenseService - Service principal de gestion des licences
 */
public class LicenseService implements ILicenseService {

    private final LicenseFactory factory;
    private final List<IValidationStrategy> strategies;
    private final ILicenseRepository repository;

    public LicenseService(ILicenseRepository repository) {
        this.repository = repository;
        this.factory    = new LicenseFactory();
        this.strategies = Arrays.asList(
                new ExpirationValidation(),
                new UsageLimitValidation(),
                new TenantUserLimitValidation(10)
        );
    }

    @Override
    public License createLicense(String type, String tenantId) {
        License license = factory.createLicense(type, tenantId);
        repository.save(license);
        return license;
    }

    @Override
    public void activateLicense(String key) {
        License license = repository.findByKey(key);
        if (license != null) {
            license.setStatus("ACTIVE");
            repository.save(license);
        }
    }

    @Override
    public boolean validateLicense(String key) {
        License license = repository.findByKey(key);
        if (license == null) return false;
        for (IValidationStrategy strategy : strategies) {
            if (!strategy.isValid(license)) return false;
        }
        return true;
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

    @Override
    public License getLicenseByTenantId(String tenantId) {
        return repository.findByTenantId(tenantId);
    }
}