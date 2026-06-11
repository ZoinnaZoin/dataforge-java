package com.dataforge.client;

import com.dataforge.core.EditionFilterStrategy;
import com.dataforge.core.FullStatsStrategy;
import com.dataforge.core.AggregationStrategy;
import com.dataforge.core.DataProcessorFacade;
import com.dataforge.core.LoggerObserver;
import com.dataforge.core.UsageTrackingObserver;
import com.dataforge.shared.MatchData;
import com.dataforge.shared.EditionData;
import com.dataforge.shared.TopScorerData;
import com.dataforge.shared.Result;

import java.util.List;

/**
 * ProcessingState - State Pattern.
 * Etat de traitement : menu adapte selon le tier de licence
 */
public final class ProcessingState implements IAppState {

    private int step = 0;
    private int filterYear = 0;
    private String filterTeam = "";
    private String licenseType = "";

    @Override
    public void displayMenu() {
        // Rien ici - le menu est gere dans handleInput
    }

    @Override
    public void handle(final CLIApp app, final String input) {
        handleInput(app, input);
    }

    public void handleInput(final CLIApp app, final String input) {
        licenseType = app.getCurrentLicenseType();
        String csvPath = app.getConfig().getCsvPath();

        // Etape 0 : afficher le menu et attendre le choix
        if (step == 0) {
            afficherMenuSelon(licenseType);
            step = 1;
            return;
        }

        String choice = input.trim();

        // Retour au menu principal
        if (choice.equals("0")) {
            reset(app);
            return;
        }

        switch (step) {
            case 1 -> traiterChoixMenu(app, choice, csvPath);
            case 10 -> {
                filterYear = parseYear(input);
                if (filterYear == -1) { System.out.println("[ERREUR] Annee invalide."); reset(app); return; }
                List<String> files = List.of(csvPath + "wc_all_matches.csv");
                Result result = new EditionFilterStrategy(filterYear).process(files);
                afficherResult(result);
                reset(app);
            }
            case 20 -> {
                filterYear = parseYear(input);
                if (filterYear == -1) { System.out.println("[ERREUR] Annee invalide."); reset(app); return; }
                System.out.print("Equipe : ");
                step = 21;
            }
            case 21 -> {
                filterTeam = input.trim();
                List<String> files = List.of(
                        csvPath + "wc_all_matches.csv",
                        csvPath + "wc_top_scorers.csv"
                );
                Result result = new FullStatsStrategy(filterYear, filterTeam).process(files);
                afficherResult(result);
                reset(app);
            }
            case 30 -> {
                filterYear = parseYear(input);
                if (filterYear == -1) { System.out.println("[ERREUR] Annee invalide."); reset(app); return; }
                List<String> files = List.of(
                        csvPath + "wc_all_matches.csv",
                        csvPath + "wc_top_scorers.csv"
                );
                Result result = new FullStatsStrategy(filterYear, "").process(files);
                afficherScorers(result);
                reset(app);
            }
        }
    }

    private void traiterChoixMenu(final CLIApp app, final String choice, final String csvPath) {
        switch (licenseType) {
            case "TRIAL" -> {
                if (choice.equals("1")) { System.out.print("Annee : "); step = 10; }
                else System.out.println("[ERREUR] Choix invalide.");
            }
            case "STANDARD" -> {
                switch (choice) {
                    case "1" -> { System.out.print("Annee : "); step = 10; }
                    case "2" -> { System.out.print("Annee : "); step = 20; }
                    case "3" -> { System.out.print("Annee : "); step = 30; }
                    default  -> System.out.println("[ERREUR] Choix invalide.");
                }
            }
            case "PREMIUM" -> {
                switch (choice) {
                    case "1" -> { System.out.print("Annee : "); step = 10; }
                    case "2" -> { System.out.print("Annee : "); step = 20; }
                    case "3" -> { System.out.print("Annee : "); step = 30; }
                    case "4" -> executerAgregationEditions(app);
                    case "5" -> executerBatch(app);
                    default  -> System.out.println("[ERREUR] Choix invalide.");
                }
            }
            default -> { System.out.println("[ERREUR] Licence inconnue."); reset(app); }
        }
    }

    private void afficherMenuSelon(final String licenseType) {
        System.out.println("\n── Traitement des donnees ──");
        switch (licenseType) {
            case "TRIAL" -> {
                System.out.println("[TRIAL] Acces limite : wc_all_matches.csv - 10/jour");
                System.out.println("1. Filtrer les matchs par annee");
                System.out.println("0. Retour");
            }
            case "STANDARD" -> {
                System.out.println("[STANDARD] 2 CSV : matches + top scorers");
                System.out.println("1. Filtrer les matchs par annee");
                System.out.println("2. Filtrer par annee et equipe");
                System.out.println("3. Top scorers d'une edition");
                System.out.println("0. Retour");
            }
            case "PREMIUM" -> {
                System.out.println("[PREMIUM] 3 CSV : acces complet");
                System.out.println("1. Filtrer les matchs par annee");
                System.out.println("2. Filtrer par annee et equipe");
                System.out.println("3. Top scorers d'une edition");
                System.out.println("4. Agregation historique des champions");
                System.out.println("5. Batch processing (3 CSV)");
                System.out.println("0. Retour");
            }
            default -> System.out.println("[ERREUR] Licence inconnue : " + licenseType);
        }
        System.out.print("Votre choix : ");
    }

    private void executerAgregationEditions(final CLIApp app) {
        String csvPath = app.getConfig().getCsvPath();
        List<String> files = List.of(
                csvPath + "wc_all_matches.csv",
                csvPath + "wc_top_scorers.csv",
                csvPath + "wc_all_editions.csv"
        );
        Result result = new AggregationStrategy().process(files);

        System.out.println();
        if (!result.isSuccess()) {
            System.out.println("  [ERREUR] " + result.getMessage());
            reset(app);
            return;
        }
        System.out.println("  >> " + result.getMessage());

        if (!result.getEditionRows().isEmpty()) {
            System.out.println();
            System.out.println("  ┌─ EDITIONS (" + result.getEditionRows().size() + ") " + "─".repeat(46) + "┐");
            System.out.printf("  │ %-6s │ %-15s │ %-15s │ %-20s │%n", "ANNEE", "PAYS HOTE", "CHAMPION", "TOP SCORER");
            System.out.println("  ├" + "─".repeat(66) + "┤");
            for (EditionData e : result.getEditionRows()) {
                String ts = e.getTopScorer() + " (" + e.getTopScorerGoals() + ")";
                System.out.printf("  │ %-6d │ %-15s │ %-15s │ %-20s │%n",
                        e.getYear(), trunc(e.getHost(), 15),
                        trunc(e.getChampion(), 15), trunc(ts, 20));
            }
            System.out.println("  └" + "─".repeat(66) + "┘");
        }
        reset(app);
    }

    private void executerAgregation(final CLIApp app) {
        String csvPath = app.getConfig().getCsvPath();
        List<String> files = List.of(
                csvPath + "wc_all_matches.csv",
                csvPath + "wc_top_scorers.csv",
                csvPath + "wc_all_editions.csv"
        );
        Result result = new AggregationStrategy().process(files);
        afficherResult(result);
        reset(app);
    }

    private void executerBatch(final CLIApp app) {
        System.out.println("[BATCH] Traitement des 3 CSV en cours...");
        executerAgregation(app);
    }

    private void afficherResult(final Result result) {
        System.out.println();
        if (!result.isSuccess()) {
            System.out.println("  [ERREUR] " + result.getMessage());
            return;
        }
        System.out.println("  >> " + result.getMessage());

        if (!result.getMatchRows().isEmpty()) {
            System.out.println();
            System.out.println("  ┌─ MATCHS (" + result.getMatchRows().size() + ") " + "─".repeat(50) + "┐");
            System.out.printf("  │ %-6s │ %-18s │ %-18s │ %5s │ %-18s │%n",
                    "ANNEE", "PHASE", "EQUIPE 1", "SCORE", "EQUIPE 2");
            System.out.println("  ├" + "─".repeat(78) + "┤");
            for (MatchData m : result.getMatchRows()) {
                String score = m.getScore1() + "-" + m.getScore2();
                System.out.printf("  │ %-6d │ %-18s │ %-18s │ %5s │ %-18s │%n",
                        m.getYear(), trunc(m.getStage(), 18),
                        trunc(m.getTeam1(), 18), score,
                        trunc(m.getTeam2(), 18));
            }
            System.out.println("  └" + "─".repeat(78) + "┘");
        }

        if (!result.getScorerRows().isEmpty()) {
            System.out.println();
            System.out.println("  ┌─ TOP SCORERS (" + result.getScorerRows().size() + ") " + "─".repeat(44) + "┐");
            System.out.printf("  │ %-6s │ %-22s │ %-15s │ %4s │%n", "ANNEE", "JOUEUR", "PAYS", "BUTS");
            System.out.println("  ├" + "─".repeat(58) + "┤");
            for (TopScorerData s : result.getScorerRows()) {
                System.out.printf("  │ %-6d │ %-22s │ %-15s │ %4d │%n",
                        s.getYear(), trunc(s.getPlayer(), 22),
                        trunc(s.getCountry(), 15), s.getGoals());
            }
            System.out.println("  └" + "─".repeat(58) + "┘");
        }

        if (!result.getEditionRows().isEmpty()) {
            System.out.println();
            System.out.println("  ┌─ EDITIONS (" + result.getEditionRows().size() + ") " + "─".repeat(46) + "┐");
            System.out.printf("  │ %-6s │ %-15s │ %-15s │ %-20s │%n", "ANNEE", "PAYS HOTE", "CHAMPION", "TOP SCORER");
            System.out.println("  ├" + "─".repeat(66) + "┤");
            for (EditionData e : result.getEditionRows()) {
                String ts = e.getTopScorer() + " (" + e.getTopScorerGoals() + ")";
                System.out.printf("  │ %-6d │ %-15s │ %-15s │ %-20s │%n",
                        e.getYear(), trunc(e.getHost(), 15),
                        trunc(e.getChampion(), 15), trunc(ts, 20));
            }
            System.out.println("  └" + "─".repeat(66) + "┘");
        }
    }

    private void afficherScorers(final Result result) {
        System.out.println();
        if (!result.isSuccess()) {
            System.out.println("  [ERREUR] " + result.getMessage());
            return;
        }
        System.out.println("  ┌─ TOP SCORERS (" + result.getScorerRows().size() + ") " + "─".repeat(44) + "┐");
        System.out.printf("  │ %-6s │ %-22s │ %-15s │ %4s │%n", "ANNEE", "JOUEUR", "PAYS", "BUTS");
        System.out.println("  ├" + "─".repeat(58) + "┤");
        for (TopScorerData s : result.getScorerRows()) {
            System.out.printf("  │ %-6d │ %-22s │ %-15s │ %4d │%n",
                    s.getYear(), trunc(s.getPlayer(), 22),
                    trunc(s.getCountry(), 15), s.getGoals());
        }
        System.out.println("  └" + "─".repeat(58) + "┘");
    }

    private String trunc(final String s, final int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max - 2) + ".." : s;
    }

    private int parseYear(final String input) {
        try {
            return Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void reset(final CLIApp app) {
        step = 0;
        filterYear = 0;
        filterTeam = "";
        app.setState(new LoggedInState());
    }
}