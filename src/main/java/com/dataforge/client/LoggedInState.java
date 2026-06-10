package com.dataforge.client;

import com.dataforge.license.ILicenseService;
import com.dataforge.license.License;

/**
 * LoggedInState - State Pattern
 * Etat connecte : acces aux fonctionnalites selon la licence
 */
public class LoggedInState implements IAppState {

    @Override
    public void displayMenu() {
        System.out.println("\n══════════════════════════════");
        System.out.println("1. Traiter les donnees");
        System.out.println("2. Gerer les licences");
        System.out.println("3. Gerer les utilisateurs");
        System.out.println("4. Se deconnecter");
        System.out.print("Votre choix : ");
    }

    @Override
    public void handle(CLIApp app, String input) {
        switch (input.trim()) {
            case "1" -> app.setState(new ProcessingState());
            case "2" -> app.setState(new LicenseManagementState());
            case "3" -> app.setState(new UserManagementState());
            case "4" -> {
                System.out.println("[OK] Deconnexion...");
                app.setCurrentUser(null);
                app.setState(new LoggedOutState());
            }
            default -> System.out.println("[ERREUR] Choix invalide.");
        }
    }
}
