package com.qa.api;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads the base URL from config.properties so no URL is hardcoded in a test.
 * Override on the command line with -DbaseUrl=...
 */
public final class ApiConfig {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = ApiConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                PROPS.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not load config.properties", e);
        }
    }

    private ApiConfig() {
    }

    public static String baseUrl() {
        String override = System.getProperty("baseUrl");
        if (override != null && !override.isBlank() && !override.startsWith("${")) {
            return override;
        }
        return PROPS.getProperty("baseUrl");
    }
}
