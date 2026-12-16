package com.dbit.javalabrunner.models;

/**
 * Resume interface (Module 3 & Lab #7).
 * Demonstrates interface method, default method, and static method.
 */
public interface Resume {
    String biodata();

    default String header(String title) {
        return "=== " + title.toUpperCase() + " ===\n";
    }

    static String formatField(String label, String value) {
        String safeValue = (value == null || value.trim().isEmpty()) ? "N/A" : value.trim();
        return label + ": " + safeValue + "\n";
    }
}
