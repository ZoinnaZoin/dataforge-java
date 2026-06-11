package com.dataforge.client;

import com.dataforge.license.IAuthService;
import com.dataforge.license.User;

/**
 * RegisterState - State Pattern.
 * Etat d'inscription : l'utilisateur cree un compte et choisit son plan
 */
public final class RegisterState implements IAppState {

    private String login;
    private String password;
    private int step = 0;

    @Override
    public void displayMenu() {
        if (step == 0) {
            System.out.println("\n── Inscription ──");
            System.out.print("Login    : ");
        }
    }

    @Override
    public void handle(final CLIApp app, final String input) {
        switch (step) {
            case 0 -> {
                this.login = input.trim();
                System.out.print("Password : ");
                step++;
            }
            case 1 -> {
                this.password = input.trim();
                System.out.print("Confirmer le mot de passe : ");
                step++;
            }
            case 2 -> {
                if (!input.trim().equals(password)) {
                    System.out.println("[ERREUR] Les mots de passe ne correspondent pas.");
                    app.setState(new LoggedOutState());
                    return;
                }
                System.out.println("\nChoisissez votre plan :");
                System.out.println("1. Trial   (gratuit - 10 traitements/jour)");
                System.out.println("2. Standard");
                System.out.println("3. Premium");
                System.out.print("Votre choix : ");
                step++;
            }
            case 3 -> {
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
