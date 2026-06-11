package com.dataforge.core;

import com.dataforge.license.AppLogger;
import com.dataforge.shared.Result;

/**
 * LoggerObserver - Observer Pattern.
 * Journalise les evenements de traitement
 */
public final class LoggerObserver implements IProcessingObserver {

    private final AppLogger logger = AppLogger.getInstance();

    @Override
    public void onStart(final String filePath) {
        logger.debug("Debut du traitement : " + filePath);
    }

    @Override
    public void onEnd(final Result result) {
        if (result.isSuccess()) {
            logger.debug("Traitement termine : " + result.getMessage());
        } else {
            logger.warning("Traitement echoue : " + result.getMessage());
        }
    }

    @Override
    public void onError(final String message) {
        logger.error("Erreur de traitement : " + message);
    }
}
