package com.dataforge.client;

import com.dataforge.license.IAuthService;
import com.dataforge.license.User;

/**
 * LoginState - State Pattern
 * Etat de connexion : l'utilisateur saisit ses identifiants
 */
public class LoginState implements IAppState {

    private String login;

    @Override
    public void displayMenu() {
        System.out.println("\n── Connexion ──");
        System.out.print("Login    : ");
    }

    @Override
    public void handle(CLIApp app, String input) {
        if (login == null) {
            // Premiere saisie : le login
            this.login = input.trim();
            System.out.print("Password : ");
        } else {
            // Deuxieme saisie : le mot de passe
            String password = input.trim();
            IAuthService authService = app.getAuthService();

            User user = authService.login(login, password);
            if (user != null) {
                app.setCurrentUser(user);
                System.out.println("[OK] Connecte en tant que " + login
                        + " (licence : " + app.getCurrentLicenseType() + ")");
                app.setState(new LoggedInState());
            } else {
                System.out.println("[ERREUR] Login ou mot de passe incorrect.");
                app.setState(new LoggedOutState());
            }
        }
    }
}
