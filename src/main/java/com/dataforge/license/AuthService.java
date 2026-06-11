package com.dataforge.license;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * AuthService - Gestion de l'authentification et de l'inscription.
 */
public final class AuthService implements IAuthService {

    private final IUserRepository userRepository;
    private final ILicenseService licenseService;
    private final Set<String> activeSessions;

    public AuthService(final IUserRepository userRepository, final ILicenseService licenseService) {
        this.userRepository  = userRepository;
        this.licenseService  = licenseService;
        this.activeSessions  = new HashSet<>();
    }

    @Override
    public User register(final String login, final String pwd, final String licenseType) {
        // Verifie si le login existe deja
        if (userRepository.findByLogin(login) != null) {
            return null;
        }

        // Cree le tenant et l'utilisateur
        String tenantId = "T-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String userId   = "U-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        User user = new User(userId, login, pwd, tenantId, Role.USER);
        userRepository.save(user);

        // Cree et active la licence
        License license = licenseService.createLicense(licenseType, tenantId);
        licenseService.activateLicense(license.getKey());

        activeSessions.add(userId);
        return user;
    }

    @Override
    public User login(final String login, final String pwd) {
        User user = userRepository.findByLogin(login);
        if (user != null && user.getPasswordHash().equals(pwd)) {
            activeSessions.add(user.getUserId());
            return user;
        }
        return null;
    }

    @Override
    public void logout(final String userId) {
        activeSessions.remove(userId);
    }

    @Override
    public boolean isAuthenticated(final String userId) {
        return activeSessions.contains(userId);
    }

    @Override
    public ILicenseService getLicenseService() {
        return licenseService;
    }
}
