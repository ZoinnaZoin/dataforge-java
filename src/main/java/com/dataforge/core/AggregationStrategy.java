package com.dataforge.core;

import com.dataforge.shared.MatchData;
import com.dataforge.shared.TopScorerData;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

public class AggregationStrategy {

    public Map<String, Integer> aggregateGoalsByTeam(List<MatchData> matches) {
        Map<String, Integer> goalsByTeam = new HashMap<>();

        for (MatchData match : matches) {
            String t1 = match.getTeam1();
            String t2 = match.getTeam2();

            goalsByTeam.put(t1, goalsByTeam.getOrDefault(t1, 0) + match.getScore1());
            goalsByTeam.put(t2, goalsByTeam.getOrDefault(t2, 0) + match.getScore2());
        }

        return goalsByTeam;
    }

    public Map<String, Double> calculateAverageAssists(List<TopScorerData> scorers) {
        return scorers.stream()
                .collect(Collectors.groupingBy(
                        TopScorerData::getPlayer,
                        Collectors.averagingDouble(s -> (double) s.getAssists() / s.getMatchesPlayed())
                ));
    }
}