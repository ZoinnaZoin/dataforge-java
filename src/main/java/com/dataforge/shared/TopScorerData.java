package com.dataforge.shared;

/**
 * TopScorerData - Represente un meilleur buteur de la Coupe du Monde
 * Correspond aux colonnes du fichier wc_top_scorers.csv
 */
public class TopScorerData {

    private int year;
    private String player;
    private String country;
    private int goals;
    private int assists;
    private int matchesPlayed;
    private String teamResult;

    public TopScorerData() {}

    public TopScorerData(int year, String player, String country,
                         int goals, int assists, int matchesPlayed, String teamResult) {
        this.year         = year;
        this.player       = player;
        this.country      = country;
        this.goals        = goals;
        this.assists      = assists;
        this.matchesPlayed = matchesPlayed;
        this.teamResult   = teamResult;
    }

    public int getYear()              { return year; }
    public String getPlayer()         { return player; }
    public String getCountry()        { return country; }
    public int getGoals()             { return goals; }
    public int getAssists()           { return assists; }
    public int getMatchesPlayed()     { return matchesPlayed; }
    public String getTeamResult()     { return teamResult; }

    public void setYear(int year)                    { this.year = year; }
    public void setPlayer(String player)             { this.player = player; }
    public void setCountry(String country)           { this.country = country; }
    public void setGoals(int goals)                  { this.goals = goals; }
    public void setAssists(int assists)              { this.assists = assists; }
    public void setMatchesPlayed(int matchesPlayed)  { this.matchesPlayed = matchesPlayed; }
    public void setTeamResult(String teamResult)     { this.teamResult = teamResult; }

    @Override
    public String toString() {
        return year + " | " + player + " (" + country + ") | "
                + goals + " buts | " + teamResult;
    }
}