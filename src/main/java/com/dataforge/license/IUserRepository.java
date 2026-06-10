package com.dataforge.license;

import java.util.List;

public interface IUserRepository {
    void save(User user);
    User findById(String userId);
    User findByLogin(String login);
    void delete(String userId);
    List<User> findAll();
}