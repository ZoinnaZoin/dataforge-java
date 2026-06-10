package com.dataforge.core;

public interface IProcessingObserver {
    void onStart(String processName);
    void onProgress(String processName, int current, int total);
    void onFinish(String processName, String result);
    void onError(String processName, String errorMessage);
}