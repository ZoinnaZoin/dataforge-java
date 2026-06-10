package com.dataforge.client;

import com.dataforge.license.IAuthService;
import com.dataforge.license.User;

/**
 * LoginState - State Pattern
 * Etat de connexion
 */
public class LoginState implements IAppState {

    private String login;
    private int step = 0;

    @Override
    public void displayMenu() {
        if (step == 0) {
            System.out.println("\n── Connexion ──");
            System.out.print("Login    : ");
        }
    }

    @Override
    public void handle(CLIApp app, String input) {
        switch (step) {
            case 0 -> {
                this.login = input.trim();
                System.out.print("Password : ");
                step++;
            }
            case 1 -> {
                String password = input.trim();
                User user = app.getAuthService().login(login, password);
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
}