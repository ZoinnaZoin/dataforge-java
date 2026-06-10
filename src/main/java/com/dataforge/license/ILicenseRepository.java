package com.dataforge.license;

public interface ILicenseRepository {
    void save(License license);
    License findByKey(String key);
    void delete(String key);
}