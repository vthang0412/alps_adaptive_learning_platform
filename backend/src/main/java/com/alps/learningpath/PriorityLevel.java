package com.alps.learningpath;

public enum PriorityLevel {
    LOW,
    MEDIUM,
    HIGH;

    public static PriorityLevel parseOrDefault(String raw, PriorityLevel fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return PriorityLevel.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }
}

