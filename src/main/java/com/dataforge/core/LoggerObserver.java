package com.dataforge.core;

public class LoggerObserver implements IProcessingObserver {

    @Override
    public void onStart(String processName) {
        System.out.println("[INFO] Démarrage du traitement : " + processName);
    }

    @Override
    public void onProgress(String processName, int current, int total) {
        System.out.println("[INFO] Progression [" + processName + "] : " + current + " / " + total);
    }

    @Override
    public void onFinish(String processName, String result) {
        System.out.println("[INFO] Fin du traitement [" + processName + "] : " + result);
    }

    @Override
    public void onError(String processName, String errorMessage) {
        System.err.println("[ERROR] Erreur dans [" + processName + "] : " + errorMessage);
    }
}