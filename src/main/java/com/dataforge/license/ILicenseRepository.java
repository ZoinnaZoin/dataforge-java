package com.dataforge.license;

/**
 * ILicenseRepository - Interface de persistance des licences
 */
public interface ILicenseRepository {
    void save(License license);
    License findByKey(String key);
    void delete(String key);
}