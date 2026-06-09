package com.dataforge;

import com.dataforge.license.AppConfig;
import com.dataforge.license.AppLogger;

public class MainTest {
    public static void main(String[] args) {
        // Test AppConfig
        AppConfig config = AppConfig.getInstance();
        System.out.println("Log level : " + config.getLogLevel());
        System.out.println("CSV path  : " + config.getCsvPath());
        System.out.println("Licenses  : " + config.getLicenseFile());
        System.out.println("Users     : " + config.getUsersFile());

        // Test AppLogger
        AppLogger logger = AppLogger.getInstance();
        logger.debug("Test message DEBUG");
        logger.warning("Test message WARNING");
        logger.error("Test message ERROR");
    }
}