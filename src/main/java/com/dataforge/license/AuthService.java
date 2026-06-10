package com.dataforge.license;

import java.util.HashSet;
import java.util.Set;

public class AuthService implements IAuthService {

    private IUserRepository userRepository;
    // Suivre users connéctés
    private Set<String> activeSessions;

    public AuthService(IUserRepository userRepository) {
        this.userRepository = userRepository;
        this.activeSessions = new HashSet<>();
    }

    @Override
    public User login(String login, String pwd) {
        User user = userRepository.findByLogin(login);
        //  Verification du mot de passe
        if (user != null && user.getPasswordHash().equals(pwd)) {
            activeSessions.add(user.getUserId());
            return user;
        }
        return null;
    }

    @Override
    public void logout(String userId) {
        activeSessions.remove(userId);
    }

    @Override
    public boolean isAuthenticated(String userId) {
        return activeSessions.contains(userId);
    }
}