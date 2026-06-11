package com.dataforge.core;

import com.dataforge.license.*;
import com.dataforge.shared.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests JUnit pour DataProcessorFacade
 */
class DataProcessorFacadeTest {

    private DataProcessorFacade facade;
    private ILicenseService licenseService;
    private ILicenseRepository licenseRepository;

    private final String MATCHES_CSV  = "data/wc_all_matches.csv";
    private final String SCORERS_CSV  = "data/wc_top_scorers.csv";
    private final String EDITIONS_CSV = "data/wc_all_editions.csv";

    @BeforeEach
    void setUp() {
        licenseRepository = new EncryptedJsonLicenseRepository("storage/test_licenses.json");
        licenseService    = new LicenseService(licenseRepository);
        facade            = new DataProcessorFacade(licenseService);
    }

    // ── Tests avec licence TRIAL ──

    @Test
    void testProcessData_licenceTrial_filtrageParAnnee() {
        License license = licenseService.createLicense("TRIAL", "T-TEST01");
        licenseService.activateLicense(license.getKey());

        List<String> files = List.of(MATCHES_CSV);
        Result result = new EditionFilterStrategy(2018).process(files);

        assertTrue(result.isSuccess());
        assertFalse(result.getMatchRows().isEmpty());
        result.getMatchRows().forEach(m -> assertEquals(2018, m.getYear()));
    }

    @Test
    void testProcessData_licenceTrialInvalide_retourneErreur() {
        License license = licenseService.createLicense("TRIAL", "T-TEST02");
        licenseService.revokeLicense(license.getKey());

        boolean valid = licenseService.validateLicense(license.getKey());
        assertFalse(valid, "Une licence revoquee ne doit pas etre valide");
    }

    @Test
    void testProcessData_licenceTrial_limiteUsage() {
        TrialLicense trial = new TrialLicense("TRIAL-TEST", "T-TEST03", LocalDate.now().plusDays(30));
        trial.setUsageCount(10);
        trial.setLastResetDate(LocalDate.now());

        UsageLimitValidation validation = new UsageLimitValidation();
        assertFalse(validation.isValid(trial), "Limite de 10 atteinte - doit etre invalide");
    }

    // ── Tests avec licence STANDARD ──

    @Test
    void testProcessData_licenceStandard_acces2CSV() {
        List<String> files = List.of(MATCHES_CSV, SCORERS_CSV);
        Result result = new FullStatsStrategy(1998, "France").process(files);

        assertTrue(result.isSuccess());
        assertFalse(result.getMatchRows().isEmpty());
        result.getMatchRows().forEach(m ->
            assertTrue(m.getTeam1().equals("France") || m.getTeam2().equals("France")));
    }

    @Test
    void testProcessData_licenceStandard_filtreAnneeEquipe() {
        List<String> files = List.of(MATCHES_CSV, SCORERS_CSV);
        Result result = new FullStatsStrategy(2018, "France").process(files);

        assertTrue(result.isSuccess());
        assertEquals(3, result.getMatchRows().size(), "France a joue 3 matchs en 2018 dans le dataset");
    }

    @Test
    void testProcessData_licenceStandard_anneeInexistante() {
        List<String> files = List.of(MATCHES_CSV, SCORERS_CSV);
        Result result = new FullStatsStrategy(1900, "").process(files);

        assertFalse(result.isSuccess(), "Annee inexistante doit retourner echec");
    }

    // ── Tests avec licence PREMIUM ──

    @Test
    void testProcessData_licencePremium_acces3CSV() {
        List<String> files = List.of(MATCHES_CSV, SCORERS_CSV, EDITIONS_CSV);
        Result result = new AggregationStrategy().process(files);

        assertTrue(result.isSuccess());
        assertEquals(184, result.getMatchRows().size());
        assertEquals(22, result.getScorerRows().size());
        assertEquals(22, result.getEditionRows().size());
    }

    @Test
    void testProcessData_licencePremium_batchProcessing() {
        License license = licenseService.createLicense("PREMIUM", "T-TEST04");
        licenseService.activateLicense(license.getKey());

        List<String> files = List.of(MATCHES_CSV, SCORERS_CSV, EDITIONS_CSV);
        Result result = facade.batchProcess(files, license.getKey());

        assertTrue(result.isSuccess());
        assertFalse(result.getMatchRows().isEmpty());
    }

    @Test
    void testProcessData_batchAvecLicenseTrial_retourneErreur() {
        License license = licenseService.createLicense("TRIAL", "T-TEST05");
        licenseService.activateLicense(license.getKey());

        List<String> files = List.of(MATCHES_CSV, SCORERS_CSV, EDITIONS_CSV);
        Result result = facade.batchProcess(files, license.getKey());

        assertFalse(result.isSuccess(), "Batch doit etre refuse pour licence Trial");
    }

    // ── Tests Observer ──

    @Test
    void testObserver_ajoutObserver() {
        LoggerObserver observer = new LoggerObserver();
        facade.addObserver(observer);
        // Pas d exception = OK
        assertNotNull(facade);
    }

    // ── Tests validation licence ──

    @Test
    void testValidation_licenceExpiree() {
        TrialLicense trial = new TrialLicense("TRIAL-EXP", "T-TEST06",
                LocalDate.now().minusDays(1));
        trial.setStatus("ACTIVE");

        ExpirationValidation validation = new ExpirationValidation();
        assertFalse(validation.isValid(trial), "Licence expiree doit etre invalide");
    }

    @Test
    void testValidation_licenceActive() {
        StandardLicense standard = new StandardLicense("STD-TEST", "T-TEST07",
                LocalDate.now().plusYears(1));
        standard.setStatus("ACTIVE");

        ExpirationValidation validation = new ExpirationValidation();
        assertTrue(validation.isValid(standard), "Licence active doit etre valide");
    }
}
