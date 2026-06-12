package com.dreamportal.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Singleton configuration manager.
 * Reads config.properties from the classpath and exposes typed getters.
 */
public class ConfigManager {

    private static final Logger log = LogManager.getLogger(ConfigManager.class);
    private static ConfigManager instance;
    private final Properties properties = new Properties();

    private ConfigManager() {
        loadProperties();
    }

    public static synchronized ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }

    private void loadProperties() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (is == null) {
                throw new RuntimeException("config.properties not found on classpath!");
            }
            properties.load(is);
            log.info("Configuration loaded successfully from config.properties");
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }

    public String get(String key) {
        String value = System.getProperty(key, properties.getProperty(key));
        if (value == null) {
            log.warn("Property '{}' not found in config", key);
        }
        return value;
    }

    public String get(String key, String defaultValue) {
        return System.getProperty(key, properties.getProperty(key, defaultValue));
    }

    public int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(get(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            log.warn("Could not parse int for key '{}', using default {}", key, defaultValue);
            return defaultValue;
        }
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        return Boolean.parseBoolean(get(key, String.valueOf(defaultValue)));
    }

    // ---- Convenience accessors ----

    public String getBrowser()          { return get("browser", "chrome"); }
    public boolean isHeadless()         { return getBoolean("headless", false); }
    public String getBaseUrl()          { return get("base.url"); }
    public String getDreamsDiaryUrl()   { return get("dreams.diary.url"); }
    public String getDreamsTotalUrl()   { return get("dreams.total.url"); }
    public int getImplicitWait()        { return getInt("implicit.wait", 10); }
    public int getExplicitWait()        { return getInt("explicit.wait", 15); }
    public int getPageLoadTimeout()     { return getInt("page.load.timeout", 30); }
    public int getExpectedTotalDreams() { return getInt("expected.total.dreams", 10); }
    public int getExpectedGoodDreams()  { return getInt("expected.good.dreams", 6); }
    public int getExpectedBadDreams()   { return getInt("expected.bad.dreams", 4); }
    public int getExpectedRecurringDreams() { return getInt("expected.recurring.dreams", 2); }
    public int getLoadingAnimationTimeout() { return getInt("loading.animation.timeout", 5); }
    public String getScreenshotsDir()   { return get("screenshots.dir", "screenshots"); }
    public boolean takeScreenshotOnFailure() { return getBoolean("take.screenshot.on.failure", true); }
    public String getOpenAiApiKey()     { return get("openai.api.key", ""); }
    public String getOpenAiModel()      { return get("openai.model", "gpt-3.5-turbo"); }
    public int getOpenAiMaxTokens()     { return getInt("openai.max.tokens", 50); }
}
