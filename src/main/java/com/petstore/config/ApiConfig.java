package com.petstore.config;

/**
 * Abstraction for API configuration access.
 * Implementations can load from properties files, environment variables, or test stubs.
 */
public interface ApiConfig {

    String getBaseUrl();

    String getApiKey();

    int getConnectTimeout();

    int getReadTimeout();

    int getRetryCount();

    long getMaxResponseTime();

    String get(String key);

    String get(String key, String defaultValue);

    int getInt(String key, int defaultValue);

    boolean getBoolean(String key, boolean defaultValue);
}
