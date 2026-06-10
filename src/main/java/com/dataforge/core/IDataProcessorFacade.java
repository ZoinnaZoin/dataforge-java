package com.dataforge.core;

import com.dataforge.shared.Result;

import java.util.List;

/**
 * IDataProcessorFacade - Facade Pattern
 * Point d'entree unique pour le traitement des donnees
 */
public interface IDataProcessorFacade {
    Result processData(List<String> filePaths, String licenseKey, String userId);
    Result batchProcess(List<String> filePaths, String licenseKey);
    void addObserver(IProcessingObserver observer);
}