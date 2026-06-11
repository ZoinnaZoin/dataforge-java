package com.dataforge.shared;

/**
 * EditionData - Represente une edition de la Coupe du Monde
 * Correspond aux colonnes du fichier wc_all_editions.csv
 */
public class EditionData {

    private int year;
    private String host;
    private String champion;
    private String runnerUp;
    private int teams;
    private int goals;
    private double goalsPerMatch;
    private String topScorer;
    private int topScorerGoals;
    private boolean hostWon;

    public EditionData() {}

    public EditionData(int year, String host, String champion, String runnerUp,
                       int teams, int goals, double goalsPerMatch,
                       String topScorer, int topScorerGoals, boolean hostWon) {
        this.year          = year;
        this.host          = host;
        this.champion      = champion;
        this.runnerUp      = runnerUp;
        this.teams         = teams;
        this.goals         = goals;
        this.goalsPerMatch = goalsPerMatch;
        this.topScorer     = topScorer;
        this.topScorerGoals = topScorerGoals;
        this.hostWon       = hostWon;
    }

    public int getYear()            { return year; }
    public String getHost()         { return host; }
    public String getChampion()     { return champion; }
    public String getRunnerUp()     { return runnerUp; }
    public int getTeams()           { return teams; }
    public int getGoals()           { return goals; }
    public double getGoalsPerMatch(){ return goalsPerMatch; }
    public String getTopScorer()    { return topScorer; }
    public int getTopScorerGoals()  { return topScorerGoals; }
    public boolean isHostWon()      { return hostWon; }

    public void setYear(int year)                    { this.year = year; }
    public void setHost(String host)                 { this.host = host; }
    public void setChampion(String champion)         { this.champion = champion; }
    public void setRunnerUp(String runnerUp)         { this.runnerUp = runnerUp; }
    public void setTeams(int teams)                  { this.teams = teams; }
    public void setGoals(int goals)                  { this.goals = goals; }
    public void setGoalsPerMatch(double goalsPerMatch){ this.goalsPerMatch = goalsPerMatch; }
    public void setTopScorer(String topScorer)       { this.topScorer = topScorer; }
    public void setTopScorerGoals(int topScorerGoals){ this.topScorerGoals = topScorerGoals; }
    public void setHostWon(boolean hostWon)          { this.hostWon = hostWon; }

    @Override
    public String toString() {
        return year + " | Host: " + host + " | Champion: " + champion
                + " | Top scorer: " + topScorer + " (" + topScorerGoals + " buts)";
    }
}
