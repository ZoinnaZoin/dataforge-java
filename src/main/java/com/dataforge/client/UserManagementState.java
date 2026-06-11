package com.dataforge.client;

/**
 * UserManagementState - State Pattern.
 * Etat de gestion des utilisateurs
 */
public final class UserManagementState implements IAppState {

    @Override
    public void displayMenu() {
        System.out.println("\n── Gestion des utilisateurs ──");
        System.out.println("1. Voir mon profil");
        System.out.println("2. Supprimer mon compte");
        System.out.println("0. Retour");
        System.out.print("Votre choix : ");
    }

    @Override
    public void handle(final CLIApp app, final String input) {
        switch (input.trim()) {
            case "1" -> {
                System.out.println("[INFO] Login : " + app.getCurrentUser().getLogin());
                System.out.println("[INFO] Tenant : " + app.getCurrentUser().getTenantId());
                System.out.println("[INFO] Role : " + app.getCurrentUser().getRole());
            }
            case "2" -> {
                app.getTenantManager().deleteUser(app.getCurrentUser().getUserId());
                System.out.println("[OK] Compte supprime.");
                app.setCurrentUser(null);
                app.setState(new LoggedOutState());
            }
            case "0" -> app.setState(new LoggedInState());
            default  -> System.out.println("[ERREUR] Choix invalide.");
        }
    }
}
