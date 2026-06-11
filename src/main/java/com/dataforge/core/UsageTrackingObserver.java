package com.dataforge.core;

import com.dataforge.license.ILicenseService;
import com.dataforge.shared.Result;

/**
 * UsageTrackingObserver - Observer Pattern.
 * Incremente le compteur d'usage de la licence apres chaque traitement
 */
public final class UsageTrackingObserver implements IProcessingObserver {

    private final String licenseKey;
    private final ILicenseService licenseService;

    public UsageTrackingObserver(final String licenseKey, final ILicenseService licenseService) {
        this.licenseKey     = licenseKey;
        this.licenseService = licenseService;
    }

    @Override
    public void onStart(final String filePath) {
        // Rien au demarrage
    }

    @Override
    public void onEnd(final Result result) {
        if (result.isSuccess()) {
            // Incremente le compteur uniquement si le traitement a reussi
            licenseService.trackUsage(licenseKey);
        }
    }

    @Override
    public void onError(final String message) {
        // Pas d'incrementation en cas d'erreur
    }
}
