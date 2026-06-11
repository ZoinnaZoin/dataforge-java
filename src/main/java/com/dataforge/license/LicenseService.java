package com.dataforge.license;

import java.util.List;

public class LicenseService implements ILicenseService {

    private ILicenseRepository repository;
    private LicenseFactory factory;
    private List<IValidationStrategy> strategies;

    // Le constructeur pour injecter les mocks
    public LicenseService(ILicenseRepository repository, LicenseFactory factory, List<IValidationStrategy> strategies) {
        this.repository = repository;
        this.factory = factory;
        this.strategies = strategies;
    }

    @Override
    public License createLicense(String type, String tenantId) {
        License newLicense = factory.createLicense(type, tenantId);
        repository.save(newLicense);
        return newLicense;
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
        if (license != null) repository.save(license);
    }

    @Override
    public void trackUsage(String key) {
        License license = repository.findByKey(key);
        if (license != null) repository.save(license);
    }

    @Override
    public License getLicense(String key) {
        return repository.findByKey(key);
    }

    // La méthode qui manquait la dernière fois !
    @Override
    public void activateLicense(String key) {
        License license = repository.findByKey(key);
        if (license != null) {
            repository.save(license);
        }
    }

    @Override
    public License getLicenseByTenantId(String tenantId) {
        return null;
    }
}