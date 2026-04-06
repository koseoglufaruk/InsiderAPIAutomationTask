package com.petstore.utils;

import java.util.UUID;

/**
 * Utility class for generating unique test data values.
 * Reduces duplication of inline UUID manipulation across test classes.
 */
public final class TestDataUtils {

    private static final int DEFAULT_UUID_LENGTH = 8;

    private TestDataUtils() {
    }

    /**
     * Generates a unique name with the given prefix and a short UUID suffix.
     * Example: uniqueName("Updated") -> "Updated-a1b2c3d4"
     */
    public static String uniqueName(String prefix) {
        return prefix + "-" + shortUuid(DEFAULT_UUID_LENGTH);
    }

    /**
     * Generates a unique name with a custom UUID length.
     */
    public static String uniqueName(String prefix, int uuidLength) {
        return prefix + "-" + shortUuid(uuidLength);
    }

    /**
     * Returns a truncated UUID string of the requested length.
     */
    public static String shortUuid(int length) {
        return UUID.randomUUID().toString().substring(0, length);
    }

    /**
     * Returns a short UUID using the default length (8 characters).
     */
    public static String shortUuid() {
        return shortUuid(DEFAULT_UUID_LENGTH);
    }
}
