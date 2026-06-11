package com.dataforge.license;

/**
 * IAuthService - Interface d'authentification.
 */
public interface IAuthService {
    User register(final String login, final String pwd, final String licenseType);
    User login(final String login, final String pwd);
    void logout(final String userId);
    boolean isAuthenticated(final String userId);
    ILicenseService getLicenseService();
}
