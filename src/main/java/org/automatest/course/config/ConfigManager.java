package org.automatest.course.config;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Properties;

/**
 * Thread-safe configuration resolver obeying strict precedence:
 * 1. JVM System Properties (-Dkey=value)
 * 2. Classpath config.properties
 * 3. Built-in deterministic defaults
 */
public final class ConfigManager {

    private static final Properties FILE_PROPERTIES = loadProperties();

    private ConfigManager() {
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = ConfigManager.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load config.properties from classpath", e);
        }
        return props;
    }

    public static String get(String key, String defaultValue) {
        String sysVal = System.getProperty(key);
        if (sysVal != null && !sysVal.isBlank()) {
            return sysVal.trim();
        }
        String fileVal = FILE_PROPERTIES.getProperty(key);
        if (fileVal != null && !fileVal.isBlank()) {
            return fileVal.trim();
        }
        return defaultValue;
    }

    public static String getBaseUrl() {
        String url = get("baseUrl", "http://localhost:8080");
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public static String getOfficialDemoUrl() {
        String url = get("officialDemoUrl", "https://www.selenium.dev/selenium/web");
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public static String getBrowser() {
        return get("browser", "chrome").toLowerCase();
    }

    public static String getExecutionMode() {
        return get("executionMode", "local").toLowerCase();
    }

    public static String getGridUrl() {
        return get("gridUrl", "http://localhost:4444/wd/hub");
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(get("headless", "true"));
    }

    public static int getExplicitWaitSeconds() {
        return Integer.parseInt(get("explicitWaitSeconds", "10"));
    }

    public static Duration getExplicitWaitDuration() {
        return Duration.ofSeconds(getExplicitWaitSeconds());
    }

    public static int getThreadCount() {
        return Integer.parseInt(get("threadCount", "3"));
    }
}
