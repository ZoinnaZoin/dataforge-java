package com.dataforge.client;

import com.dataforge.license.IAuthService;
import com.dataforge.license.User;

/**
 * RegisterState - State Pattern
 * Etat d'inscription : l'utilisateur cree un compte et choisit son plan
 */
public class RegisterState implements IAppState {

    private String login;
    private String password;
    private int step = 0;

    @Override
    public void displayMenu() {
        System.out.println("\n── Inscription ──");
        System.out.print("Login    : ");
    }

    @Override
    public void handle(CLIApp app, String input) {
        switch (step) {
            case 0 -> {
                // Saisie du login
                this.login = input.trim();
                System.out.print("Password : ");
                step++;
            }
            case 1 -> {
                // Saisie du mot de passe
                this.password = input.trim();
                System.out.print("Confirmer le mot de passe : ");
                step++;
            }
            case 2 -> {
                // Confirmation du mot de passe
                if (!input.trim().equals(password)) {
                    System.out.println("[ERREUR] Les mots de passe ne correspondent pas.");
                    app.setState(new LoggedOutState());
                    return;
                }
                // Choix du plan
                System.out.println("\nChoisissez votre plan :");
                System.out.println("1. Trial   (gratuit - 10 traitements/jour)");
                System.out.println("2. Standard");
                System.out.println("3. Premium");
                System.out.print("Votre choix : ");
                step++;
            }
            case 3 -> {
                // Choix du plan
                String licenseType = switch (input.trim()) {
                    case "1" -> "TRIAL";
                    case "2" -> "STANDARD";
                    case "3" -> "PREMIUM";
                    default  -> null;
                };

                if (licenseType == null) {
                    System.out.println("[ERREUR] Choix invalide.");
                    app.setState(new LoggedOutState());
                    return;
                }

                // Cree le compte
                IAuthService authService = app.getAuthService();
                User user = authService.register(login, password, licenseType);

                if (user != null) {
                    app.setCurrentUser(user);
                    System.out.println("[OK] Compte cree - licence " + licenseType + " activee.");
                    app.setState(new LoggedInState());
                } else {
                    System.out.println("[ERREUR] Ce login existe deja.");
                    app.setState(new LoggedOutState());
                }
            }
        }
    }
}
