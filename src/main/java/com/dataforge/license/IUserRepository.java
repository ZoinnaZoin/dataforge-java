package com.dataforge.license;

/**
 * IUserRepository - Interface de persistance des utilisateurs.
 */
public interface IUserRepository {
    void save(final User user);
    User findByLogin(final String login);
    void delete(final String userId);
}
