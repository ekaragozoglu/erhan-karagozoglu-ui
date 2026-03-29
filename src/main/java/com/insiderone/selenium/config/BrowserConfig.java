package com.insiderone.selenium.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.Duration;

public final class BrowserConfig {

    private static final Logger LOG = LogManager.getLogger(BrowserConfig.class);

    public static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(25);
    public static final Duration LEVER_API_CARD_TIMEOUT = Duration.ofSeconds(45);

    public static String resolveBrowserName() {
        String fromSys = System.getProperty("browser");
        if (fromSys != null && !fromSys.isBlank()) {
            return fromSys.trim().toLowerCase();
        }
        String fromEnv = System.getenv("BROWSER");
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv.trim().toLowerCase();
        }
        LOG.warn("No browser set (use -Dbrowser=chrome or BROWSER=firefox). Defaulting to chrome.");
        return "chrome";
    }

    public static boolean resolveHeadless() {
        String fromSys = System.getProperty("headless");
        if (fromSys != null && !fromSys.isBlank()) {
            return Boolean.parseBoolean(fromSys.trim());
        }
        String fromEnv = System.getenv("HEADLESS");
        if (fromEnv != null && !fromEnv.isBlank()) {
            return Boolean.parseBoolean(fromEnv.trim());
        }
        return false;
    }

    private BrowserConfig() {
    }
}
