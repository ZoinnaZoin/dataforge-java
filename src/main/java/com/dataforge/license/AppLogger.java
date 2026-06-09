package com.dataforge.utils; // À adapter selon la structure exacte de vos packages

import com.dataforge.license.AppConfig; // Import de votre AppConfig

public class AppLogger {

    private static AppLogger instance;

    // Constructeur privé - Singleton
    private AppLogger() {
    }

    // Retourne l'unique instance
    public static AppLogger getInstance() {
        if (instance == null) {
            instance = new AppLogger();
        }
        return instance;
    }

    // Méthode pour les messages de débogage (les détails techniques)
    public void debug(String message) {
        if (isLevelEnabled("DEBUG")) {
            System.out.println("[DEBUG] " + message);
        }
    }

    // Méthode pour les avertissements (problèmes mineurs n'empêchant pas le fonctionnement)
    public void warning(String message) {
        if (isLevelEnabled("WARNING")) {
            System.out.println("\u001B[33m[WARNING] " + message + "\u001B[0m"); // Affichage en jaune
        }
    }

    // Méthode pour les erreurs critiques
    public void error(String message) {
        if (isLevelEnabled("ERROR")) {
            System.err.println("\u001B[31m[ERROR] " + message + "\u001B[0m"); // Affichage en rouge via System.err
        }
    }

    //  savoir si on doit afficher le message en fonction du fichier app.properties
    private boolean isLevelEnabled(String messageLevel) {
        // récupère le niveau configuré dans AppConfig (ex: "DEBUG", "WARNING", ou "ERROR")
        String currentConfigLevel = AppConfig.getInstance().getLogLevel().toUpperCase();

        switch (currentConfigLevel) {
            case "DEBUG":
                return true;
            case "WARNING":
                return messageLevel.equals("WARNING") || messageLevel.equals("ERROR");
            case "ERROR":
                return messageLevel.equals("ERROR");
            default:
                return true;
        }
    }
}