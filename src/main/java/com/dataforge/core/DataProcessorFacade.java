package com.dataforge.core;

import com.dataforge.license.ILicenseService;
import com.dataforge.license.License;
import com.dataforge.license.TrialLicense;
import com.dataforge.license.StandardLicense;
import com.dataforge.license.PremiumLicense;
import com.dataforge.license.AppLogger;
import com.dataforge.license.AppConfig;
import com.dataforge.shared.Result;

import java.util.ArrayList;
import java.util.List;

/**
 * DataProcessorFacade - Facade Pattern.
 * Orchestre la validation de licence, le choix de strategie et les observers
 */
public final class DataProcessorFacade implements IDataProcessorFacade {

    private final ILicenseService licenseService;
    private final List<IProcessingObserver> observers;
    private final AppLogger logger;
    private final AppConfig config;

    public DataProcessorFacade(final ILicenseService licenseService) {
        this.licenseService = licenseService;
        this.observers      = new ArrayList<>();
        this.logger         = AppLogger.getInstance();
        this.config         = AppConfig.getInstance();

        // Ajoute le logger observer par defaut
        this.observers.add(new LoggerObserver());
    }

    @Override
    public Result processData(final List<String> filePaths, final String licenseKey, final String userId) {
        // Notifie le debut
        for (IProcessingObserver obs : observers) {
            obs.onStart(filePaths.toString());
        }

        // Valide la licence
        if (!licenseService.validateLicense(licenseKey)) {
            Result error = new Result();
            error.setSuccess(false);
            error.setMessage("[ERREUR] Licence invalide ou expiree.");
            for (IProcessingObserver obs : observers) obs.onError(error.getMessage());
            return error;
        }

        // Selectionne la strategie selon le type de licence
        License license = licenseService.getLicense(licenseKey);
        IProcessingStrategy strategy = selectStrategy(license, filePaths);

        // Execute le traitement
        Result result = strategy.process(filePaths);

        // Notifie la fin
        for (IProcessingObserver obs : observers) obs.onEnd(result);

        return result;
    }

    @Override
    public Result batchProcess(final List<String> filePaths, final String licenseKey) {
        logger.debug("Batch processing lance");

        if (!licenseService.validateLicense(licenseKey)) {
            Result error = new Result();
            error.setSuccess(false);
            error.setMessage("[ERREUR] Licence invalide pour le batch.");
            return error;
        }

        License license = licenseService.getLicense(licenseKey);
        if (!(license instanceof PremiumLicense)) {
            Result error = new Result();
            error.setSuccess(false);
            error.setMessage("[ERREUR] Le batch processing necessite une licence Premium.");
            return error;
        }

        return new AggregationStrategy().process(filePaths);
    }

    @Override
    public void addObserver(final IProcessingObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    // Choisit la strategie selon le type de licence
    private IProcessingStrategy selectStrategy(final License license, final List<String> filePaths) {
        String csvPath = config.getCsvPath();

        if (license instanceof TrialLicense) {
            List<String> trialFiles = List.of(csvPath + "wc_all_matches.csv");
            return new EditionFilterStrategy(0);
        } else if (license instanceof StandardLicense) {
            return new FullStatsStrategy(0, "");
        } else {
            return new AggregationStrategy();
        }
    }
}
