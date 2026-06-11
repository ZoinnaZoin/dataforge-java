package com.dataforge.core;

import com.dataforge.shared.MatchData;
import com.dataforge.shared.Result;

import java.util.ArrayList;
import java.util.List;

/**
 * EditionFilterStrategy - Strategy Pattern.
 * Licence TRIAL : 1 CSV (wc_all_matches.csv), filtrage par annee uniquement
 */
public final class EditionFilterStrategy implements IProcessingStrategy {

    private final MatchCsvParser parser = new MatchCsvParser();
    private int filterYear;

    public EditionFilterStrategy(final int filterYear) {
        this.filterYear = filterYear;
    }

    @Override
    public Result process(final List<String> filePaths) {
        Result result = new Result();

        // Trial : on utilise seulement le premier fichier (matches)
        if (filePaths == null || filePaths.isEmpty()) {
            result.setSuccess(false);
            result.setMessage("Aucun fichier fourni.");
            return result;
        }

        String matchesFile = filePaths.get(0);
        List<MatchData> allMatches = parser.parse(matchesFile);

        // Filtre par annee
        List<MatchData> filtered = new ArrayList<>();
        for (MatchData match : allMatches) {
            if (match.getYear() == filterYear) {
                filtered.add(match);
            }
        }

        if (filtered.isEmpty()) {
            result.setSuccess(false);
            result.setMessage("Aucun match trouve pour l'annee " + filterYear);
            return result;
        }

        result.setSuccess(true);
        result.setMessage(filtered.size() + " match(s) trouve(s) pour " + filterYear);
        result.setMatchRows(filtered);
        return result;
    }

    public int getFilterYear()              {
        return filterYear;
    }
    public void setFilterYear(final int filterYear){
        this.filterYear = filterYear;
    }
}
