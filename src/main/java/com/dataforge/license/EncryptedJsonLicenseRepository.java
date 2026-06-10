package com.dataforge.license;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * EncryptedJsonLicenseRepository - Persistance des licences en JSON + Base64
 */
public class EncryptedJsonLicenseRepository implements ILicenseRepository {

    private final String filePath;
    private final Gson gson;

    public EncryptedJsonLicenseRepository(String filePath) {
        this.filePath = filePath;
        this.gson     = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class,
                        (JsonDeserializer<LocalDate>) (json, t, ctx) ->
                                LocalDate.parse(json.getAsString()))
                .registerTypeAdapter(LocalDate.class,
                        (JsonSerializer<LocalDate>) (src, t, ctx) ->
                                new JsonPrimitive(src.toString()))
                .registerTypeAdapter(License.class, new LicenseAdapter())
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
    public void save(License license) {
        List<License> licenses = loadAll();
        licenses.removeIf(l -> l.getKey().equals(license.getKey()));
        licenses.add(license);
        saveAll(licenses);
    }

    @Override
    public License findByKey(String key) {
        return loadAll().stream()
                .filter(l -> l.getKey().equals(key))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void delete(String key) {
        List<License> licenses = loadAll();
        licenses.removeIf(l -> l.getKey().equals(key));
        saveAll(licenses);
    }

    private List<License> loadAll() {
        try {
            String encoded = new String(Files.readAllBytes(Paths.get(filePath)));
            if (encoded.isEmpty()) return new ArrayList<>();
            String json = new String(Base64.getDecoder().decode(encoded.trim()));
            Type listType = new TypeToken<List<License>>(){}.getType();
            List<License> licenses = gson.fromJson(json, listType);
            return licenses != null ? licenses : new ArrayList<>();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private void saveAll(List<License> licenses) {
        try (FileWriter writer = new FileWriter(filePath)) {
            String json    = gson.toJson(licenses);
            String encoded = Base64.getEncoder().encodeToString(json.getBytes());
            writer.write(encoded);
        } catch (IOException e) {
            System.err.println("[LicenseRepository] Erreur ecriture : " + e.getMessage());
        }
    }

    // Adaptateur pour serialiser/deserialiser les sous-classes de License
    private static class LicenseAdapter implements JsonDeserializer<License>, JsonSerializer<License> {

        @Override
        public License deserialize(JsonElement json, Type t, JsonDeserializationContext ctx) throws JsonParseException {
            JsonObject obj  = json.getAsJsonObject();
            String type     = obj.get("type").getAsString();
            return switch (type) {
                case "TRIAL"    -> ctx.deserialize(json, TrialLicense.class);
                case "STANDARD" -> ctx.deserialize(json, StandardLicense.class);
                case "PREMIUM"  -> ctx.deserialize(json, PremiumLicense.class);
                default         -> throw new JsonParseException("Type de licence inconnu : " + type);
            };
        }

        @Override
        public JsonElement serialize(License src, Type t, JsonSerializationContext ctx) {
            JsonObject obj = ctx.serialize(src).getAsJsonObject();
            String type = src instanceof TrialLicense ? "TRIAL"
                    : src instanceof StandardLicense ? "STANDARD"
                    : "PREMIUM";
            obj.addProperty("type", type);
            return obj;
        }
    }
}