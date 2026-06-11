package com.dataforge.license;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * EncryptedJsonLicenseRepository - Persistance des licences en JSON + Base64.
 */
public final class EncryptedJsonLicenseRepository implements ILicenseRepository {

    private final String filePath;
    private final Gson gson;

    public EncryptedJsonLicenseRepository(final String filePath) {
        this.filePath = filePath;
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class,
                        (JsonDeserializer<LocalDate>) (json, t, ctx) -> LocalDate.parse(json.getAsString()))
                .registerTypeAdapter(LocalDate.class,
                        (JsonSerializer<LocalDate>) (src, t, ctx) -> new JsonPrimitive(src.toString()))
                .create();
        initFile();
    }

    private void initFile() {
        File file = new File(filePath);
        if (!file.exists()) {
            file.getParentFile().mkdirs();
            saveAllWrapped(new ArrayList<>());
        }
    }

    @Override
    public void save(final License license) {
        List<LicenseWrapper> wrappers = loadAllWrapped();
        wrappers.removeIf(w -> w.key.equals(license.getKey()));
        wrappers.add(new LicenseWrapper(license));
        saveAllWrapped(wrappers);
    }

    @Override
    public License findByKey(final String key) {
        return loadAllWrapped().stream()
                .filter(w -> w.key.equals(key))
                .map(LicenseWrapper::toLicense)
                .findFirst()
                .orElse(null);
    }

    @Override
    public License findByTenantId(final String tenantId) {
        return loadAllWrapped().stream()
                .filter(w -> tenantId.equals(w.tenantId))
                .map(LicenseWrapper::toLicense)
                .findFirst()
                .orElse(null);
    }

    @Override
    public void delete(final String key) {
        List<LicenseWrapper> wrappers = loadAllWrapped();
        wrappers.removeIf(w -> w.key.equals(key));
        saveAllWrapped(wrappers);
    }

    private List<LicenseWrapper> loadAllWrapped() {
        try {
            File f = new File(filePath);
            if (!f.exists() || f.length() == 0) return new ArrayList<>();
            String encoded = new String(Files.readAllBytes(Paths.get(filePath))).trim();
            if (encoded.isEmpty()) return new ArrayList<>();
            String json = new String(Base64.getDecoder().decode(encoded));
            Type listType = new TypeToken<List<LicenseWrapper>>(){ }.getType();
            List<LicenseWrapper> list = gson.fromJson(json, listType);
            return list != null ? list : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("[LicenseRepo] loadAll error: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private void saveAllWrapped(final List<LicenseWrapper> wrappers) {
        try (FileWriter writer = new FileWriter(filePath)) {
            String json    = gson.toJson(wrappers);
            String encoded = Base64.getEncoder().encodeToString(json.getBytes());
            writer.write(encoded);
        } catch (IOException e) {
            System.err.println("[LicenseRepo] save error: " + e.getMessage());
        }
    }

    // Classe interne pour wrapper la licence avec son type
    private static class LicenseWrapper {
        private String type;
        private String key;
        private String tenantId;
        private String expiresAt;
        private int usageCount;
        private String status;
        // Champs specifiques Trial
        private int maxUsage;
        private String lastResetDate;

        LicenseWrapper() { }

        LicenseWrapper(License license) {
            this.key        = license.getKey();
            this.tenantId   = license.getTenantId();
            this.expiresAt  = license.getExpiresAt() != null ? license.getExpiresAt().toString() : null;
            this.usageCount = license.getUsageCount();
            this.status     = license.getStatus();

            if (license instanceof TrialLicense trial) {
                this.type          = "TRIAL";
                this.maxUsage      = trial.getMaxUsage();
                this.lastResetDate = trial.getLastResetDate() != null ? trial.getLastResetDate().toString() : null;
            } else if (license instanceof StandardLicense) {
                this.type = "STANDARD";
            } else if (license instanceof PremiumLicense) {
                this.type = "PREMIUM";
            }
        }

        License toLicense() {
            License license;
            if ("TRIAL".equals(type)) {
                TrialLicense trial = new TrialLicense();
                trial.setMaxUsage(maxUsage);
                if (lastResetDate != null) trial.setLastResetDate(LocalDate.parse(lastResetDate));
                license = trial;
            } else if ("STANDARD".equals(type)) {
                license = new StandardLicense();
            } else {
                license = new PremiumLicense();
            }
            license.setKey(key);
            license.setTenantId(tenantId);
            if (expiresAt != null) license.setExpiresAt(LocalDate.parse(expiresAt));
            license.setUsageCount(usageCount);
            license.setStatus(status != null ? status : "ACTIVE");
            return license;
        }
    }
}
