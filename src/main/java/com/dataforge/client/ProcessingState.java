package com.dataforge.client;

import com.dataforge.core.*;
import com.dataforge.license.License;
import com.dataforge.license.ILicenseService;
import com.dataforge.shared.*;

import java.util.Arrays;
import java.util.List;

/**
 * ProcessingState - State Pattern
 * Etat de traitement : menu adapte selon le tier de licence
 */
public class ProcessingState implements IAppState {

    private int step = 0;
    private int filterYear = 0;
    private String filterTeam = "";
    private String licenseType = "";

    @Override
    public void displayMenu() {
        System.out.println("\n── Traitement des donnees ──");
    }

    @Override
    public void handle(CLIApp app, String input) {
        licenseType = app.getCurrentLicenseType();

        if (step == 0) {
            afficherMenuSelon(licenseType);
            step++;
            return;
        }

        String choice = input.trim();

        // Retour
        if (choice.equals("0")) {
            app.setState(new LoggedInState());
            return;
        }

        switch (licenseType) {
            case "TRIAL"    -> handleTrial(app, choice);
            case "STANDARD" -> handleStandard(app, choice);
            case "PREMIUM"  -> handlePremium(app, choice);
            default         -> System.out.println("[ERREUR] Licence inconnue.");
        }
    }

    private void afficherMenuSelon(String licenseType) {
        switch (licenseType) {
            case "TRIAL" -> {
                System.out.println("[TRIAL] Acces limite : wc_all_matches.csv - 10/jour");
                System.out.println("1. Filtrer les matchs par annee");
                System.out.println("0. Retour");
            }
            case "STANDARD" -> {
                System.out.println("[STANDARD] Acces : matches + top scorers");
                System.out.println("1. Filtrer les matchs par annee");
                System.out.println("2. Filtrer par annee et equipe");
                System.out.println("3. Top scorers d'une edition");
                System.out.println("0. Retour");
            }
            case "PREMIUM" -> {
                System.out.println("[PREMIUM] Acces complet - 3 CSV");
                System.out.println("1. Filtrer les matchs par annee");
                System.out.println("2. Filtrer par annee et equipe");
                System.out.println("3. Top scorers d'une edition");
                System.out.println("4. Agregation historique des champions");
                System.out.println("5. Batch processing (3 CSV)");
                System.out.println("0. Retour");
            }
        }
        System.out.print("Votre choix : ");
    }

    private void handleTrial(CLIApp app, String choice) {
        if (choice.equals("1")) {
            System.out.print("Annee : ");
            step = 10;
        } else {
            System.out.println("[ERREUR] Choix invalide.");
        }
    }

    private void handleStandard(CLIApp app, String choice) {
        switch (choice) {
            case "1" -> { System.out.print("Annee : "); step = 10; }
            case "2" -> { System.out.print("Annee : "); step = 20; }
            case "3" -> { System.out.print("Annee : "); step = 30; }
            default  -> System.out.println("[ERREUR] Choix invalide.");
        }
    }

    private void handlePremium(CLIApp app, String choice) {
        switch (choice) {
            case "1" -> { System.out.print("Annee : "); step = 10; }
            case "2" -> { System.out.print("Annee : "); step = 20; }
            case "3" -> { System.out.print("Annee : "); step = 30; }
            case "4" -> executerAgregation(app);
            case "5" -> executerBatch(app);
            default  -> System.out.println("[ERREUR] Choix invalide.");
        }
    }

    // Appele apres saisie de l'annee ou de l'equipe
    public void handleInput(CLIApp app, String input) {
        String csvPath = app.getConfig().getCsvPath();

        switch (step) {
            // Filtre par annee (Trial/Standard/Premium)
            case 11 -> {
                filterYear = parseYear(input);
                if (filterYear == -1) { System.out.println("[ERREUR] Annee invalide."); reset(app); return; }
                List<String> files = List.of(csvPath + "wc_all_matches.csv");
                Result result = new EditionFilterStrategy(filterYear).process(files);
                afficherResult(result);
                reset(app);
            }
            // Filtre par annee + equipe
            case 21 -> { filterYear = parseYear(input); System.out.print("Equipe : "); step = 22; }
            case 22 -> {
                filterTeam = input.trim();
                List<String> files = List.of(
                    csvPath + "wc_all_matches.csv",
                    csvPath + "wc_top_scorers.csv"
                );
                Result result = new FullStatsStrategy(filterYear, filterTeam).process(files);
                afficherResult(result);
                reset(app);
            }
            // Top scorers
            case 31 -> {
                filterYear = parseYear(input);
                List<String> files = List.of(
                    csvPath + "wc_all_matches.csv",
                    csvPath + "wc_top_scorers.csv"
                );
                Result result = new FullStatsStrategy(filterYear, "").process(files);
                afficherScorers(result);
                reset(app);
            }
            default -> { step++; handle(app, input); }
        }
    }

    private void executerAgregation(CLIApp app) {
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

    private void executerBatch(CLIApp app) {
        System.out.println("[BATCH] Traitement des 3 CSV en cours...");
        executerAgregation(app);
    }

    private void afficherResult(Result result) {
        System.out.println("\n" + result);
        if (result.isSuccess()) {
            for (MatchData m : result.getMatchRows()) {
                System.out.println("  " + m);
            }
            for (TopScorerData s : result.getScorerRows()) {
                System.out.println("  " + s);
            }
            for (EditionData e : result.getEditionRows()) {
                System.out.println("  " + e);
            }
        }
    }

    private void afficherScorers(Result result) {
        System.out.println("\n" + result);
        if (result.isSuccess()) {
            for (TopScorerData s : result.getScorerRows()) {
                System.out.println("  " + s);
            }
        }
    }

    private int parseYear(String input) {
        try { return Integer.parseInt(input.trim()); }
        catch (NumberFormatException e) { return -1; }
    }

    private void reset(CLIApp app) {
        step = 0;
        filterYear = 0;
        filterTeam = "";
        app.setState(new LoggedInState());
    }
}
