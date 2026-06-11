package com.dataforge.core;

import com.dataforge.shared.TopScorerData;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * TopScorerCsvParser - Lit le fichier wc_top_scorers.csv.
 * Colonnes : edition, year, player, country, position, goals, assists, penalties, matches_played, host, team_result
 */
public final class TopScorerCsvParser implements ICsvParser<TopScorerData> {

    @Override
    public List<TopScorerData> parse(final String filePath) {
        List<TopScorerData> scorers = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                if (line.trim().isEmpty()) continue;

                String[] cols = line.split(",", -1);

                if (cols.length < 9) continue;

                try {
                    TopScorerData scorer = new TopScorerData();
                    scorer.setYear(Integer.parseInt(cols[1].trim()));
                    scorer.setPlayer(cols[2].trim());
                    scorer.setCountry(cols[3].trim());
                    scorer.setGoals(Integer.parseInt(cols[5].trim()));
                    scorer.setAssists(parseIntSafe(cols[6].trim()));
                    scorer.setMatchesPlayed(parseIntSafe(cols[8].trim()));
                    scorer.setTeamResult(cols[10].trim());
                    scorers.add(scorer);
                } catch (NumberFormatException e) {
                    // Ignore les lignes mal formees
                }
            }
        } catch (IOException e) {
            System.err.println("[TopScorerCsvParser] Erreur lecture fichier : " + filePath);
        }

        return scorers;
    }

    private int parseIntSafe(final String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
