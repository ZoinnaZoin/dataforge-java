package com.dataforge.client;

/**
 * LoggedOutState - State Pattern.
 * Etat initial : l'utilisateur n'est pas connecte
 * Actions disponibles : login, s'inscrire, quitter
 */
public final class LoggedOutState implements IAppState {

    @Override
    public void displayMenu() {
        System.out.println("\n╔══════════════════════════════╗");
        System.out.println("║     DataForge Platform       ║");
        System.out.println("╚══════════════════════════════╝");
        System.out.println("1. Se connecter");
        System.out.println("2. S'inscrire");
        System.out.println("3. Quitter");
        System.out.print("Votre choix : ");
    }

    @Override
    public void handle(final CLIApp app, final String input) {
        switch (input.trim()) {
            case "1" -> app.setState(new LoginState());
            case "2" -> app.setState(new RegisterState());
            case "3" -> {
                System.out.println("Au revoir !");
                app.setRunning(false);
            }
            default -> System.out.println("[ERREUR] Choix invalide.");
        }
    }
}
