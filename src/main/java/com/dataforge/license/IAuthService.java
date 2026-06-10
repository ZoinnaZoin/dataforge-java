package com.dataforge.license;

public interface IAuthService {
    User login(String login, String pwd);
    void logout(String userId);
    boolean isAuthenticated(String userId);
}