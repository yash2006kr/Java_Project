package com.dbit.javalabrunner.converters;

/**
 * Currency converter utility (Lab #6 - Packages).
 * Supports Dollar, Euro, Yen to INR and vice versa.
 */
public class CurrencyConverter {
    public static final double USD_TO_INR = 84.50;
    public static final double EUR_TO_INR = 91.20;
    public static final double JPY_TO_INR = 0.55;

    public static double dollarToInr(double dollars) {
        return dollars * USD_TO_INR;
    }

    public static double inrToDollar(double inr) {
        return inr / USD_TO_INR;
    }

    public static double euroToInr(double euros) {
        return euros * EUR_TO_INR;
    }

    public static double inrToEuro(double inr) {
        return inr / EUR_TO_INR;
    }

    public static double yenToInr(double yen) {
        return yen * JPY_TO_INR;
    }

    public static double inrToYen(double inr) {
        return inr / JPY_TO_INR;
    }
}
