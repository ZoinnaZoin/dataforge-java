package com.dataforge.shared;

public class TopScorerData {

    private int goals;
    private String firstName;
    private String lastName;
    private String teamName;

    public TopScorerData() {}

    // init avec tous les champs
    public TopScorerData(int goals, String firstName, String lastName, String teamName) {
        this.goals = goals;
        this.firstName = firstName;
        this.lastName = lastName;
        this.teamName = teamName;
    }

    public int getGoals() { return goals; }
    public void setGoals(int goals) { this.goals = goals; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName; }
}