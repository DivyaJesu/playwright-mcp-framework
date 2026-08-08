package com.framework.core;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;
import java.util.Map;

public class ValidationUtils {
    public static void assertEquals(String message, Object expected, Object actual) {
        if (expected == null && actual == null) {
            return;
        }
        if (expected != null && expected.equals(actual)) {
            return;
        }
        throw new AssertionError(message + ". Expected: " + expected + ", Actual: " + actual);
    }

    public static void assertTrue(String message, boolean condition) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void validateApiUsers(JsonNode response) {
        assertTrue("API response should be a JSON array", response.isArray());
        assertTrue("API response should contain at least one user", response.size() > 0);
    }

    public static void validateDbResultsNotEmpty(List<Map<String, Object>> results) {
        assertTrue("Database query should return at least one row", results != null && !results.isEmpty());
    }
}
