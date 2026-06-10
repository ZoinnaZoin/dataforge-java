package com.dataforge.core;

import com.dataforge.shared.MatchData;
import com.dataforge.shared.TopScorerData;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AggregationStrategy {

    public Map<String, Integer> aggregateGoalsByTeam(List<MatchData> matches) {
        return matches.stream()
                .collect(Collectors.groupingBy(
                        MatchData::getTeam,
                        Collectors.summingInt(MatchData::getGoals)
                ));
    }

    public Map<String, Double> calculateAverageAssists(List<TopScorerData> scorers) {
        return scorers.stream()
                .collect(Collectors.groupingBy(
                        TopScorerData::getPlayer,
                        Collectors.averagingDouble(s -> (double) s.getAssists() / s.getMatchesPlayed())
                ));
    }
}