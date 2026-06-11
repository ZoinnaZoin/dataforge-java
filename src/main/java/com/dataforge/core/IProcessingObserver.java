package com.dataforge.core;

import com.dataforge.shared.Result;

/**
 * IProcessingObserver - Observer Pattern.
 * Notifie les evenements de traitement
 */
public interface IProcessingObserver {
    void onStart(final String filePath);
    void onEnd(final Result result);
    void onError(final String message);
}
