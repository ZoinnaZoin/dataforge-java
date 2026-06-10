package com.dataforge.license;

/**
 * IAuthService - Interface d'authentification
 */
public interface IAuthService {
    User register(String login, String pwd, String licenseType);
    User login(String login, String pwd);
    void logout(String userId);
    boolean isAuthenticated(String userId);
    ILicenseService getLicenseService();
}