package com.dataforge.license;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * UserRepository - Persistance des utilisateurs en JSON + Base64.
 */
public final class UserRepository implements IUserRepository {

    private final String filePath;
    private final Gson gson;

    public UserRepository(final String filePath) {
        this.filePath = filePath;
        this.gson     = new GsonBuilder()
                .registerTypeAdapter(java.time.LocalDate.class,
                        new com.google.gson.JsonDeserializer<java.time.LocalDate>() {
                            public java.time.LocalDate deserialize(com.google.gson.JsonElement json,
                                    java.lang.reflect.Type t,
                                    com.google.gson.JsonDeserializationContext ctx) {
                                return java.time.LocalDate.parse(json.getAsString());
                            }
                        })
                .registerTypeAdapter(java.time.LocalDate.class,
                        new com.google.gson.JsonSerializer<java.time.LocalDate>() {
                            public com.google.gson.JsonElement serialize(java.time.LocalDate src,
                                    java.lang.reflect.Type t,
                                    com.google.gson.JsonSerializationContext ctx) {
                                return new com.google.gson.JsonPrimitive(src.toString());
                            }
                        })
                .create();
        initFile();
    }

    private void initFile() {
        File file = new File(filePath);
        if (!file.exists()) {
            file.getParentFile().mkdirs();
            saveAll(new ArrayList<>());
        }
    }

    @Override
    public void save(final User user) {
        List<User> users = loadAll();
        users.removeIf(u -> u.getUserId().equals(user.getUserId()));
        users.add(user);
        saveAll(users);
    }

    @Override
    public User findByLogin(final String login) {
        return loadAll().stream()
                .filter(u -> u.getLogin().equals(login))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void delete(final String userId) {
        List<User> users = loadAll();
        users.removeIf(u -> u.getUserId().equals(userId));
        saveAll(users);
    }

    private List<User> loadAll() {
        try {
            File f = new File(filePath);
            if (!f.exists() || f.length() == 0) return new ArrayList<>();
            String encoded = new String(Files.readAllBytes(Paths.get(filePath))).trim();
            if (encoded.isEmpty()) return new ArrayList<>();
            String json = new String(Base64.getDecoder().decode(encoded));
            Type listType = new TypeToken<List<User>>(){ }.getType();
            List<User> users = gson.fromJson(json, listType);
            return users != null ? users : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("[UserRepo] loadAll error: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private void saveAll(final List<User> users) {
        try (FileWriter writer = new FileWriter(filePath)) {
            String json    = gson.toJson(users);
            String encoded = Base64.getEncoder().encodeToString(json.getBytes());
            writer.write(encoded);
        } catch (IOException e) {
            System.err.println("[UserRepository] Erreur ecriture : " + e.getMessage());
        }
    }
}
