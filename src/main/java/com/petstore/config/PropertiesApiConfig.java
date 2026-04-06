package com.petstore.config;

import com.petstore.utils.LogUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Properties-file-based implementation of {@link ApiConfig}.
 * Loads configuration from classpath resources with system property override support.
 */
public class PropertiesApiConfig implements ApiConfig {

    private final Properties properties;

    public PropertiesApiConfig(String resourcePath) {
        this.properties = new Properties();
        loadFromClasspath(resourcePath);
    }

    private void loadFromClasspath(String resourcePath) {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (stream != null) {
                properties.load(stream);
                LogUtils.info("Configuration loaded from: {}", resourcePath);
            } else {
                LogUtils.warn("Configuration file not found: {}", resourcePath);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load configuration: " + resourcePath, e);
        }
    }

    @Override
    public String get(String key) {
        String systemValue = System.getProperty(key);
        return systemValue != null ? systemValue : properties.getProperty(key);
    }

    @Override
    public String get(String key, String defaultValue) {
        String value = get(key);
        return value != null ? value : defaultValue;
    }

    @Override
    public int getInt(String key, int defaultValue) {
        String value = get(key);
        if (value == null) return defaultValue;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            LogUtils.warn("Invalid integer for key '{}': '{}'. Using default: {}", key, value, defaultValue);
            return defaultValue;
        }
    }

    @Override
    public boolean getBoolean(String key, boolean defaultValue) {
        String value = get(key);
        return value != null ? Boolean.parseBoolean(value) : defaultValue;
    }

    @Override
    public String getBaseUrl() {
        return get("BASE_URL");
    }

    @Override
    public String getApiKey() {
        return get("API_KEY");
    }

    @Override
    public int getConnectTimeout() {
        return getInt("CONNECT_TIMEOUT", 10000);
    }

    @Override
    public int getReadTimeout() {
        return getInt("READ_TIMEOUT", 30000);
    }

    @Override
    public int getRetryCount() {
        return getInt("RETRY_COUNT", 1);
    }

    @Override
    public long getMaxResponseTime() {
        return getInt("MAX_RESPONSE_TIME_MS", 5000);
    }
}
