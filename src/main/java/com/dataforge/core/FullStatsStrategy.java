package com.dataforge.core;

import com.dataforge.shared.MatchData;
import com.dataforge.shared.Result;
import com.dataforge.shared.TopScorerData;

import java.util.ArrayList;
import java.util.List;

/**
 * FullStatsStrategy - Strategy Pattern.
 * Licence STANDARD : 2 CSV (wc_all_matches + wc_top_scorers)
 * Filtres combines + top scorers par edition
 */
public final class FullStatsStrategy implements IProcessingStrategy {

    private final MatchCsvParser matchParser           = new MatchCsvParser();
    private final TopScorerCsvParser topScorerParser   = new TopScorerCsvParser();

    private int filterYear;
    private String filterTeam;

    public FullStatsStrategy(final int filterYear, final String filterTeam) {
        this.filterYear = filterYear;
        this.filterTeam = filterTeam;
    }

    @Override
    public Result process(final List<String> filePaths) {
        Result result = new Result();

        // Standard : 2 fichiers obligatoires
        if (filePaths == null || filePaths.size() < 2) {
            result.setSuccess(false);
            result.setMessage("Deux fichiers CSV requis pour la licence Standard.");
            return result;
        }

        String matchesFile = filePaths.get(0);
        String scorersFile = filePaths.get(1);

        // Charge et filtre les matchs
        List<MatchData> allMatches = matchParser.parse(matchesFile);
        List<MatchData> filteredMatches = new ArrayList<>();

        for (MatchData match : allMatches) {
            boolean yearOk = (filterYear == 0) || (match.getYear() == filterYear);
            boolean teamOk = (filterTeam == null || filterTeam.isEmpty())
                    || match.getTeam1().equalsIgnoreCase(filterTeam)
                    || match.getTeam2().equalsIgnoreCase(filterTeam);

            if (yearOk && teamOk) {
                filteredMatches.add(match);
            }
        }

        // Charge et filtre les top scorers
        List<TopScorerData> allScorers = topScorerParser.parse(scorersFile);
        List<TopScorerData> filteredScorers = new ArrayList<>();

        for (TopScorerData scorer : allScorers) {
            boolean yearOk = (filterYear == 0) || (scorer.getYear() == filterYear);
            if (yearOk) {
                filteredScorers.add(scorer);
            }
        }

        if (filteredMatches.isEmpty() && filteredScorers.isEmpty()) {
            result.setSuccess(false);
            result.setMessage("Aucune donnee trouvee pour les criteres selectionnes.");
            return result;
        }

        result.setSuccess(true);
        result.setMessage(filteredMatches.size() + " match(s) et "
                + filteredScorers.size() + " buteur(s) trouves.");
        result.setMatchRows(filteredMatches);
        result.setScorerRows(filteredScorers);
        return result;
    }

    public int getFilterYear()                  {
        return filterYear;
    }
    public String getFilterTeam()               {
        return filterTeam;
    }
    public void setFilterYear(final int filterYear)   {
        this.filterYear = filterYear;
    }
    public void setFilterTeam(final String filterTeam){
        this.filterTeam = filterTeam;
    }
}
