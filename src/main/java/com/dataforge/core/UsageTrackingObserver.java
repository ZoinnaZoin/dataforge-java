package com.dataforge.core;

import com.dataforge.license.ILicenseService;
import com.dataforge.shared.Result;

/**
 * UsageTrackingObserver - Observer Pattern
 * Incremente le compteur d'usage de la licence apres chaque traitement
 */
public class UsageTrackingObserver implements IProcessingObserver {

    private final String licenseKey;
    private final ILicenseService licenseService;

    public UsageTrackingObserver(String licenseKey, ILicenseService licenseService) {
        this.licenseKey     = licenseKey;
        this.licenseService = licenseService;
    }

    @Override
    public void onStart(String filePath) {
        // Rien au demarrage
    }

    @Override
    public void onEnd(Result result) {
        if (result.isSuccess()) {
            // Incremente le compteur uniquement si le traitement a reussi
            licenseService.trackUsage(licenseKey);
        }
    }

    @Override
    public void onError(String message) {
        // Pas d'incrementation en cas d'erreur
    }
}