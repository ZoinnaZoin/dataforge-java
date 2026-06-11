package com.dataforge.license;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * AppConfig - Singleton.
 * Lit la configuration depuis config/app.properties
 */
public final class AppConfig {

    private static AppConfig instance;

    private String logLevel;
    private String csvPath;
    private String licenseFile;
    private String usersFile;

    // Constructeur prive - Singleton
    private AppConfig() {
        load("config/app.properties");
    }

    // Retourne l'unique instance
    public static AppConfig getInstance() {
        if (instance == null) {
            instance = new AppConfig();
        }
        return instance;
    }

    // Charge le fichier app.properties
    private void load(final String filePath) {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(filePath)) {
            props.load(fis);
            this.logLevel    = props.getProperty("log.level", "DEBUG");
            this.csvPath     = props.getProperty("csv.path", "data/");
            this.licenseFile = props.getProperty("license.file", "storage/licenses.json");
            this.usersFile   = props.getProperty("users.file", "storage/users.json");
        } catch (IOException e) {
            // Valeurs par defaut si le fichier est introuvable
            this.logLevel    = "DEBUG";
            this.csvPath     = "data/";
            this.licenseFile = "storage/licenses.json";
            this.usersFile   = "storage/users.json";
            System.err.println("[AppConfig] Fichier de config introuvable, valeurs par defaut utilisees.");
        }
    }

    public String getLogLevel()    {
        return logLevel;
    }
    public String getCsvPath()     {
        return csvPath;
    }
    public String getLicenseFile() {
        return licenseFile;
    }
    public String getUsersFile()   {
        return usersFile;
    }
}
