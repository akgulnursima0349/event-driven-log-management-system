package com.eventdriven.log.common.constants;

/**
 * Log seviyeleri
 */
public enum LogLevel {
    TRACE,
    DEBUG,
    INFO,
    WARN,
    ERROR,
    FATAL;

    public static boolean isValid(String level) {
        if (level == null) {
            return false;
        }
        try {
            valueOf(level.toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static boolean shouldFilter(String level) {
        return "DEBUG".equalsIgnoreCase(level) || "TRACE".equalsIgnoreCase(level);
    }
}

