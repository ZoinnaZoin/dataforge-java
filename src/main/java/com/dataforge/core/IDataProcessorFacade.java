package com.dataforge.core;

public interface IDataProcessorFacade {
    void addObserver(IProcessingObserver observer);
    void removeObserver(IProcessingObserver observer);
    void processData();
}