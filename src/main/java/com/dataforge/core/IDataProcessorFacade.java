package com.dataforge.core;

import com.dataforge.shared.Result;

import java.util.List;

/**
 * IDataProcessorFacade - Facade Pattern.
 * Point d'entree unique pour le traitement des donnees
 */
public interface IDataProcessorFacade {
    Result processData(final List<String> filePaths, final String licenseKey, final String userId);
    Result batchProcess(final List<String> filePaths, final String licenseKey);
    void addObserver(final IProcessingObserver observer);
}
