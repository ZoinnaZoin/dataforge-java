package com.dataforge.client;

/**
 * IAppState - State Pattern.
 * Interface commune pour tous les etats de la session CLI
 */
public interface IAppState {

    /**
     * Traite l'input de l'utilisateur selon l'etat courant.
     * @param app   l'application CLI
     * @param input la saisie de l'utilisateur
     */
    void handle(final CLIApp app, final String input);

    /**
     * Affiche le menu de l'etat courant.
     */
    void displayMenu();
}
