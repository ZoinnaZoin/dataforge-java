package com.dataforge.core;

import java.util.List;

/**
 * ICsvParser - Interface generique pour la lecture des CSV.
 * Chaque parser concret implemente cette interface pour son type de donnees
 */
public interface ICsvParser<T> {

    /**
     * Lit un fichier CSV et retourne une liste d'objets.
     * @param filePath  chemin vers le fichier CSV
     * @return          liste des objets parsesd
     */
    List<T> parse(String filePath);
}
