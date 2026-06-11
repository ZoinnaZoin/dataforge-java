package com.dataforge.shared;

import java.util.ArrayList;
import java.util.List;

/**
 * Result - Objet de retour unifie pour tous les traitements
 * Contient les donnees traitees et un message de statut
 */
public class Result {

    private boolean success;
    private String message;
    private List<MatchData> matchRows;
    private List<EditionData> editionRows;
    private List<TopScorerData> scorerRows;

    public Result() {
        this.matchRows   = new ArrayList<>();
        this.editionRows = new ArrayList<>();
        this.scorerRows  = new ArrayList<>();
    }

    public boolean isSuccess()                          { return success; }
    public String getMessage()                          { return message; }
    public List<MatchData> getMatchRows()               { return matchRows; }
    public List<EditionData> getEditionRows()           { return editionRows; }
    public List<TopScorerData> getScorerRows()          { return scorerRows; }

    public void setSuccess(boolean success)             { this.success = success; }
    public void setMessage(String message)              { this.message = message; }
    public void setMatchRows(List<MatchData> matchRows) { this.matchRows = matchRows; }
    public void setEditionRows(List<EditionData> rows)  { this.editionRows = rows; }
    public void setScorerRows(List<TopScorerData> rows) { this.scorerRows = rows; }

    @Override
    public String toString() {
        return "[" + (success ? "OK" : "ERREUR") + "] " + message;
    }
}