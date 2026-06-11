package com.dataforge.license;

/**
 * ILicenseRepository - Interface de persistance des licences.
 */
public interface ILicenseRepository {
    void save(final License license);
    License findByKey(final String key);
    License findByTenantId(final String tenantId);
    void delete(final String key);
}
