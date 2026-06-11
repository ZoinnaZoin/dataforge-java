package com.dataforge.core;

import com.dataforge.shared.MatchData;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * MatchCsvParser - Lit le fichier wc_all_matches.csv.
 * Colonnes : year, stage, team1, score1, score2, team2, venue, city, country, date, notes
 */
public final class MatchCsvParser implements ICsvParser<MatchData> {

    @Override
    public List<MatchData> parse(final String filePath) {
        List<MatchData> matches = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                // Ignore la premiere ligne (headers)
                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                // Ignore les lignes vides
                if (line.trim().isEmpty()) continue;

                String[] cols = line.split(",", -1);

                // Verifie qu'il y a assez de colonnes
                if (cols.length < 8) continue;

                try {
                    MatchData match = new MatchData();
                    match.setYear(Integer.parseInt(cols[0].trim()));
                    match.setStage(cols[1].trim());
                    match.setTeam1(cols[2].trim());
                    match.setScore1(parseScore(cols[3].trim()));
                    match.setScore2(parseScore(cols[4].trim()));
                    match.setTeam2(cols[5].trim());
                    match.setVenue(cols[6].trim());
                    match.setCity(cols[7].trim());
                    matches.add(match);
                } catch (NumberFormatException e) {
                    // Ignore les lignes mal formees
                }
            }
        } catch (IOException e) {
            System.err.println("[MatchCsvParser] Erreur lecture fichier : " + filePath);
        }

        return matches;
    }

    // Parse un score, retourne -1 si vide ou invalide
    private int parseScore(final String value) {
        if (value == null || value.isEmpty()) return -1;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
