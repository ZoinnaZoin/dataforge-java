package com.dataforge.license;

/**
 * IUserRepository - Interface de persistance des utilisateurs
 */
public interface IUserRepository {
    void save(User user);
    User findByLogin(String login);
    void delete(String userId);
}