package com.dbit.javalabrunner.converters;

/**
 * Time converter utility (Lab #6 - Packages).
 * Supports hours <-> minutes and hours <-> seconds.
 */
public class TimeConverter {
    public static double hoursToMinutes(double hours) {
        return hours * 60.0;
    }

    public static double minutesToHours(double minutes) {
        return minutes / 60.0;
    }

    public static double hoursToSeconds(double hours) {
        return hours * 3600.0;
    }

    public static double secondsToHours(double seconds) {
        return seconds / 3600.0;
    }
}
