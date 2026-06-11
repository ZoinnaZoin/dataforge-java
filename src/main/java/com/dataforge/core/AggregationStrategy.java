package com.dataforge.core;

import com.dataforge.shared.MatchData;
import com.dataforge.shared.EditionData;
import com.dataforge.shared.TopScorerData;
import com.dataforge.shared.Result;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * AggregationStrategy - Strategy Pattern.
 * Licence PREMIUM : 3 CSV, agregations cross-CSV + batch
 */
public final class AggregationStrategy implements IProcessingStrategy {

    private final MatchCsvParser matchParser         = new MatchCsvParser();
    private final TopScorerCsvParser scorerParser    = new TopScorerCsvParser();
    private final EditionCsvParser editionParser     = new EditionCsvParser();

    @Override
    public Result process(final List<String> filePaths) {
        Result result = new Result();

        if (filePaths == null || filePaths.size() < 3) {
            result.setSuccess(false);
            result.setMessage("Trois fichiers CSV requis pour la licence Premium.");
            return result;
        }

        List<MatchData> matches     = matchParser.parse(filePaths.get(0));
        List<TopScorerData> scorers = scorerParser.parse(filePaths.get(1));
        List<EditionData> editions  = editionParser.parse(filePaths.get(2));

        result.setSuccess(true);
        result.setMessage("Agregation complete : " + matches.size() + " matchs, "
                + scorers.size() + " buteurs, " + editions.size() + " editions.");
        result.setMatchRows(matches);
        result.setScorerRows(scorers);
        result.setEditionRows(editions);
        return result;
    }

    // Classement des champions toutes editions confondues
    public Map<String, Long> classementChampions(final List<EditionData> editions) {
        return editions.stream()
                .collect(Collectors.groupingBy(EditionData::getChampion, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
    }

    // Total de buts par equipe sur tous les matchs
    public Map<String, Integer> butsTotauxParEquipe(final List<MatchData> matches) {
        Map<String, Integer> buts = new HashMap<>();
        for (MatchData m : matches) {
            buts.merge(m.getTeam1(), m.getScore1(), Integer::sum);
            buts.merge(m.getTeam2(), m.getScore2(), Integer::sum);
        }
        return buts;
    }
}
