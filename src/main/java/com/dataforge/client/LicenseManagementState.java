package com.dataforge.client;

/**
 * LicenseManagementState - State Pattern.
 * Etat de gestion des licences
 */
public final class LicenseManagementState implements IAppState {

    @Override
    public void displayMenu() {
        System.out.println("\n── Gestion des licences ──");
        System.out.println("1. Voir ma licence");
        System.out.println("2. Revoquer ma licence");
        System.out.println("0. Retour");
        System.out.print("Votre choix : ");
    }

    @Override
    public void handle(final CLIApp app, final String input) {
        switch (input.trim()) {
            case "1" -> {
                String type = app.getCurrentLicenseType();
                System.out.println("[INFO] Licence actuelle : " + type);
            }
            case "2" -> {
                app.getAuthService().getLicenseService()
                        .revokeLicense(app.getCurrentUser().getTenantId());
                System.out.println("[OK] Licence revoquee.");
                app.setState(new LoggedOutState());
            }
            case "0" -> app.setState(new LoggedInState());
            default  -> System.out.println("[ERREUR] Choix invalide.");
        }
    }
}
