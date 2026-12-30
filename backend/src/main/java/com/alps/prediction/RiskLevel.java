package com.alps.prediction;

public enum RiskLevel {
    LOW,
    MEDIUM,
    HIGH;

    public static RiskLevel parseNullable(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return RiskLevel.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}

