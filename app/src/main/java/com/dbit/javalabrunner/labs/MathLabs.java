package com.dbit.javalabrunner.labs;

import com.dbit.javalabrunner.exceptions.DivisionByZeroException;

/**
 * Core Math & Exception Labs (Labs #1, #3, #5, #10).
 * Demonstrates control statements, method overloading, and exception handling.
 */
public class MathLabs {

    // Lab #1: Quadratic equation ax^2 + bx + c = 0
    public static String solveQuadratic(double a, double b, double c) {
        if (a == 0) {
            return "Not a quadratic equation (a cannot be 0).";
        }
        double d = b * b - 4 * a * c;
        if (d > 0) {
            double r1 = (-b + Math.sqrt(d)) / (2 * a);
            double r2 = (-b - Math.sqrt(d)) / (2 * a);
            return String.format("Two distinct real roots:\nRoot 1 = %.4f\nRoot 2 = %.4f", r1, r2);
        } else if (d == 0) {
            double r = -b / (2 * a);
            return String.format("Two equal real roots:\nRoot 1 = Root 2 = %.4f", r);
        } else {
            return String.format("No real roots (Discriminant = %.2f < 0).\nComplex roots exist.", d);
        }
    }

    // Lab #3: Prime number checker
    public static boolean isPrime(int n) {
        if (n <= 1) return false;
        if (n <= 3) return true;
        if (n % 2 == 0 || n % 3 == 0) return false;
        for (int i = 5; i * i <= n; i += 6) {
            if (n % i == 0 || n % (i + 2) == 0) return false;
        }
        return true;
    }

    // Lab #5: Method Overloading (area of square, rectangle, circle)
    public static double area(int side) {
        return side * side;
    }

    public static double area(double length, double width) {
        return length * width;
    }

    public static double area(double radius) {
        return Math.PI * radius * radius;
    }

    // Lab #10: Safe integer division throwing custom & chained exception
    public static int safeDivide(int a, int b) throws DivisionByZeroException {
        try {
            if (b == 0) {
                throw new ArithmeticException("Denominator is zero");
            }
            return a / b;
        } catch (ArithmeticException ex) {
            throw new DivisionByZeroException("Cannot divide " + a + " by 0!", ex);
        }
    }
}
