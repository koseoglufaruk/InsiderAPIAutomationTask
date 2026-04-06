package com.petstore.config;

/**
 * Factory for creating {@link ApiConfig} instances.
 * Respects the {@code -Denv} system property for environment-specific configuration.
 */
public final class ApiConfigFactory {

    private static final String DEFAULT_CONFIG = "config/config.properties";
    private static final String ENV_PROPERTY = "env";

    private ApiConfigFactory() {
    }

    public static ApiConfig create() {
        String env = System.getProperty(ENV_PROPERTY, "");
        String configPath = env.isEmpty()
                ? DEFAULT_CONFIG
                : "config/config-" + env + ".properties";
        return new PropertiesApiConfig(configPath);
    }

    public static ApiConfig create(String configPath) {
        return new PropertiesApiConfig(configPath);
    }
}
