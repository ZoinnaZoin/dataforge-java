package com.dataforge.core;

import com.dataforge.shared.Result;

/**
 * IProcessingObserver - Observer Pattern
 * Notifie les evenements de traitement
 */
public interface IProcessingObserver {
    void onStart(String filePath);
    void onEnd(Result result);
    void onError(String message);
}