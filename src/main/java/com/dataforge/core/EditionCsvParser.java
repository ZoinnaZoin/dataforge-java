package com.dataforge.core;

import com.dataforge.shared.EditionData;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * EditionCsvParser - Lit le fichier wc_all_editions.csv.
 * Colonnes : edition, year, host, champion, runner_up, third_place, fourth_place,
 *            teams, matches, goals, goals_per_match, attendance, top_scorer,
 *            top_scorer_country, top_scorer_goals, start_date, end_date, final_city, host_won, format
 */
public final class EditionCsvParser implements ICsvParser<EditionData> {

    @Override
    public List<EditionData> parse(final String filePath) {
        List<EditionData> editions = new ArrayList<>();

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

                if (cols.length < 15) continue;

                try {
                    EditionData edition = new EditionData();
                    edition.setYear(Integer.parseInt(cols[1].trim()));
                    edition.setHost(cols[2].trim());
                    edition.setChampion(cols[3].trim());
                    edition.setRunnerUp(cols[4].trim());
                    edition.setTeams(parseIntSafe(cols[7].trim()));
                    edition.setGoals(parseIntSafe(cols[9].trim()));
                    edition.setGoalsPerMatch(parseDoubleSafe(cols[10].trim()));
                    edition.setTopScorer(cols[12].trim());
                    edition.setTopScorerGoals(parseIntSafe(cols[14].trim()));
                    edition.setHostWon(cols[18].trim().equalsIgnoreCase("Yes"));
                    editions.add(edition);
                } catch (NumberFormatException e) {
                    // Ignore les lignes mal formees
                }
            }
        } catch (IOException e) {
            System.err.println("[EditionCsvParser] Erreur lecture fichier : " + filePath);
        }

        return editions;
    }

    private int parseIntSafe(final String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private double parseDoubleSafe(final String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}
