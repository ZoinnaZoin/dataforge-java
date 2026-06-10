package com.dataforge.core;

import java.util.ArrayList;
import java.util.List;

public class DataProcessorFacade implements IDataProcessorFacade {

    private final List<IProcessingObserver> observers;
    private final AggregationStrategy aggregationStrategy;

    public DataProcessorFacade(AggregationStrategy aggregationStrategy) {
        this.observers = new ArrayList<>();
        this.aggregationStrategy = aggregationStrategy;
    }

    @Override
    public void addObserver(IProcessingObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(IProcessingObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void processData() {
        String processName = "DataForge Core Processing";

        for (IProcessingObserver observer : observers) {
            observer.onStart(processName);
        }

        try {
            for (IProcessingObserver observer : observers) {
                observer.onProgress(processName, 50, 100);
            }

            for (IProcessingObserver observer : observers) {
                observer.onProgress(processName, 100, 100);
            }

            for (IProcessingObserver observer : observers) {
                observer.onFinish(processName, "SUCCESS");
            }
        } catch (Exception e) {
            for (IProcessingObserver observer : observers) {
                observer.onError(processName, e.getMessage());
            }
        }
    }
}