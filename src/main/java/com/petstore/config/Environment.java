package com.petstore.config;

import lombok.Getter;

@Getter
public enum Environment {

    DEV("https://petstore.swagger.io/v2"),
    STAGING("https://petstore.swagger.io/v2"),
    PROD("https://petstore.swagger.io/v2");

    private final String baseUrl;

    Environment(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public static Environment fromString(String env) {
        try {
            return Environment.valueOf(env.toUpperCase());
        } catch (IllegalArgumentException e) {
            return DEV;
        }
    }
}
