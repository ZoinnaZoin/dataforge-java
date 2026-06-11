package com.dataforge.core;

import com.dataforge.shared.Result;

import java.util.List;

/**
 * IProcessingStrategy - Strategy Pattern.
 * Interface commune pour toutes les strategies de traitement
 */
public interface IProcessingStrategy {

    /**
     * Traite les fichiers CSV selon la strategie implementee.
     * @param filePaths liste des chemins vers les fichiers CSV
     * @return          le resultat du traitement
     */
    Result process(final List<String> filePaths);
}
