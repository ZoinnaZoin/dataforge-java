package com.dataforge.core;

import com.dataforge.shared.EditionData;
import com.dataforge.shared.MatchData;
import com.dataforge.shared.TopScorerData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests JUnit pour les 3 parsers CSV
 */
class CsvParserTest {

    private MatchCsvParser matchParser;
    private TopScorerCsvParser scorerParser;
    private EditionCsvParser editionParser;

    @BeforeEach
    void setUp() {
        matchParser   = new MatchCsvParser();
        scorerParser  = new TopScorerCsvParser();
        editionParser = new EditionCsvParser();
    }

    // ── MatchCsvParser ──

    @Test
    void testMatchParser_retourneListeNonVide() {
        List<MatchData> matches = matchParser.parse("data/wc_all_matches.csv");
        assertNotNull(matches);
        assertFalse(matches.isEmpty(), "La liste des matchs ne doit pas etre vide");
    }

    @Test
    void testMatchParser_contient184Matchs() {
        List<MatchData> matches = matchParser.parse("data/wc_all_matches.csv");
        assertEquals(184, matches.size(), "Le CSV doit contenir 184 matchs");
    }

    @Test
    void testMatchParser_premierMatchAnnee1930() {
        List<MatchData> matches = matchParser.parse("data/wc_all_matches.csv");
        assertEquals(1930, matches.get(0).getYear());
    }

    @Test
    void testMatchParser_championsCorrects() {
        List<MatchData> matches = matchParser.parse("data/wc_all_matches.csv");
        MatchData premier = matches.get(0);
        assertEquals("France", premier.getTeam1());
        assertEquals("Mexico", premier.getTeam2());
        assertEquals(4, premier.getScore1());
        assertEquals(1, premier.getScore2());
    }

    @Test
    void testMatchParser_fichierInexistant_retourneListeVide() {
        List<MatchData> matches = matchParser.parse("data/inexistant.csv");
        assertNotNull(matches);
        assertTrue(matches.isEmpty(), "Un fichier inexistant doit retourner une liste vide");
    }

    @Test
    void testMatchParser_getWinner_equipe1Gagne() {
        MatchData match = new MatchData(2018, "Final", "France", 4, 2, "Croatia", "Luzhniki", "Moscow");
        assertEquals("France", match.getWinner());
    }

    @Test
    void testMatchParser_getWinner_matchNul() {
        MatchData match = new MatchData(2022, "Final", "Argentina", 3, 3, "France", "Lusail", "Lusail");
        assertEquals("Draw", match.getWinner());
    }

    // ── TopScorerCsvParser ──

    @Test
    void testScorerParser_retourneListeNonVide() {
        List<TopScorerData> scorers = scorerParser.parse("data/wc_top_scorers.csv");
        assertNotNull(scorers);
        assertFalse(scorers.isEmpty(), "La liste des buteurs ne doit pas etre vide");
    }

    @Test
    void testScorerParser_contient22Buteurs() {
        List<TopScorerData> scorers = scorerParser.parse("data/wc_top_scorers.csv");
        assertEquals(22, scorers.size(), "Le CSV doit contenir 22 buteurs");
    }

    @Test
    void testScorerParser_premierButeurAnnee1930() {
        List<TopScorerData> scorers = scorerParser.parse("data/wc_top_scorers.csv");
        assertEquals(1930, scorers.get(0).getYear());
    }

    @Test
    void testScorerParser_meilleurButeur1958() {
        List<TopScorerData> scorers = scorerParser.parse("data/wc_top_scorers.csv");
        TopScorerData fontaine = scorers.stream()
                .filter(s -> s.getYear() == 1958)
                .findFirst()
                .orElse(null);
        assertNotNull(fontaine);
        assertEquals(13, fontaine.getGoals(), "Just Fontaine doit avoir 13 buts");
    }

    @Test
    void testScorerParser_fichierInexistant_retourneListeVide() {
        List<TopScorerData> scorers = scorerParser.parse("data/inexistant.csv");
        assertNotNull(scorers);
        assertTrue(scorers.isEmpty());
    }

    // ── EditionCsvParser ──

    @Test
    void testEditionParser_retourneListeNonVide() {
        List<EditionData> editions = editionParser.parse("data/wc_all_editions.csv");
        assertNotNull(editions);
        assertFalse(editions.isEmpty(), "La liste des editions ne doit pas etre vide");
    }

    @Test
    void testEditionParser_contient22Editions() {
        List<EditionData> editions = editionParser.parse("data/wc_all_editions.csv");
        assertEquals(22, editions.size(), "Le CSV doit contenir 22 editions");
    }

    @Test
    void testEditionParser_premiereEditionUruguay1930() {
        List<EditionData> editions = editionParser.parse("data/wc_all_editions.csv");
        EditionData premiere = editions.get(0);
        assertEquals(1930, premiere.getYear());
        assertEquals("Uruguay", premiere.getChampion());
        assertEquals("Uruguay", premiere.getHost());
    }

    @Test
    void testEditionParser_edition2022Argentina() {
        List<EditionData> editions = editionParser.parse("data/wc_all_editions.csv");
        EditionData edition2022 = editions.stream()
                .filter(e -> e.getYear() == 2022)
                .findFirst()
                .orElse(null);
        assertNotNull(edition2022);
        assertEquals("Argentina", edition2022.getChampion());
        assertEquals("Qatar", edition2022.getHost());
    }

    @Test
    void testEditionParser_fichierInexistant_retourneListeVide() {
        List<EditionData> editions = editionParser.parse("data/inexistant.csv");
        assertNotNull(editions);
        assertTrue(editions.isEmpty());
    }
}
