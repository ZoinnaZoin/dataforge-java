package com.dataforge.license;

import java.util.ArrayList;
import java.util.List;

public class UserRepository implements IUserRepository {

    // stockage en mémoire temporaire pour la structure
    private List<User> users;

    public UserRepository() {
        this.users = new ArrayList<>();
    }

    @Override
    public void save(User user) {
        users.removeIf(u -> u.getUserId().equals(user.getUserId()));
        users.add(user);
    }

    @Override
    public User findById(String userId) {
        return users.stream()
                .filter(u -> u.getUserId().equals(userId))
                .findFirst()
                .orElse(null);
    }

    @Override
    public User findByLogin(String login) {
        return users.stream()
                .filter(u -> u.getLogin().equals(login))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void delete(String userId) {
        users.removeIf(u -> u.getUserId().equals(userId));
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(users);
    }
}