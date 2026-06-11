package com.dataforge.license;

/**
 * IValidationStrategy - Strategy Pattern.
 * Interface commune pour toutes les regles de validation de licence
 */
public interface IValidationStrategy {

    /**
     * Verifie si la licence est valide selon la regle implementee.
     * @param license   la licence a valider
     * @return          true si valide, false sinon
     */
    boolean isValid(final License license);
}
