package com.dataforge.license;

public class EncryptedJsonLicenseRepository implements ILicenseRepository {

    private String filePath;

    public EncryptedJsonLicenseRepository() {
        this.filePath = AppConfig.getInstance().getLicenseFile();
    }

    @Override
    public void save(License license) {
    }

    @Override
    public License findByKey(String key) {
        return null;
    }

    @Override
    public void delete(String key) {
    }

    private String encrypt(String data) {
        return data;
    }

    private String decrypt(String data) {
        return data;
    }
}