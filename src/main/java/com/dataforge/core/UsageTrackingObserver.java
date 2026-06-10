package com.dataforge.core;

import java.util.HashMap;
import java.util.Map;

public class UsageTrackingObserver implements IProcessingObserver {

    private Map<String, Integer> usageCount = new HashMap<>();

    @Override
    public void onStart(String processName) {
        usageCount.put(processName, usageCount.getOrDefault(processName, 0) + 1);
    }

    @Override
    public void onProgress(String processName, int current, int total) {
    }

    @Override
    public void onFinish(String processName, String result) {
    }

    @Override
    public void onError(String processName, String errorMessage) {
    }

    public int getUsage(String processName) {
        return usageCount.getOrDefault(processName, 0);
    }

    public Map<String, Integer> getAllUsages() {
        return usageCount;
    }
}