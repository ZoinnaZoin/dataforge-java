package com.dataforge.shared;

/**
 * MatchData - Represente un match de la Coupe du Monde
 * Correspond aux colonnes du fichier wc_all_matches.csv
 */
public class MatchData {

    private int year;
    private String stage;
    private String team1;
    private int score1;
    private int score2;
    private String team2;
    private String venue;
    private String city;

    public MatchData() {}

    public MatchData(int year, String stage, String team1, int score1,
                     int score2, String team2, String venue, String city) {
        this.year   = year;
        this.stage  = stage;
        this.team1  = team1;
        this.score1 = score1;
        this.score2 = score2;
        this.team2  = team2;
        this.venue  = venue;
        this.city   = city;
    }

    // Retourne le vainqueur du match
    public String getWinner() {
        if (score1 > score2) return team1;
        if (score2 > score1) return team2;
        return "Draw";
    }

    public int getYear()      { return year; }
    public String getStage()  { return stage; }
    public String getTeam1()  { return team1; }
    public int getScore1()    { return score1; }
    public int getScore2()    { return score2; }
    public String getTeam2()  { return team2; }
    public String getVenue()  { return venue; }
    public String getCity()   { return city; }

    public void setYear(int year)          { this.year = year; }
    public void setStage(String stage)     { this.stage = stage; }
    public void setTeam1(String team1)     { this.team1 = team1; }
    public void setScore1(int score1)      { this.score1 = score1; }
    public void setScore2(int score2)      { this.score2 = score2; }
    public void setTeam2(String team2)     { this.team2 = team2; }
    public void setVenue(String venue)     { this.venue = venue; }
    public void setCity(String city)       { this.city = city; }

    @Override
    public String toString() {
        return year + " | " + stage + " | " + team1 + " " + score1 + " - " + score2 + " " + team2;
    }
}
