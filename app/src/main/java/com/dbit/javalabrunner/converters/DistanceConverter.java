package com.dbit.javalabrunner.converters;

/**
 * Distance converter utility (Lab #6 - Packages).
 * Supports meters <-> KM and miles <-> KM.
 */
public class DistanceConverter {
    public static final double MILES_TO_KM = 1.60934;

    public static double metersToKm(double meters) {
        return meters / 1000.0;
    }

    public static double kmToMeters(double km) {
        return km * 1000.0;
    }

    public static double milesToKm(double miles) {
        return miles * MILES_TO_KM;
    }

    public static double kmToMiles(double km) {
        return km / MILES_TO_KM;
    }
}
