package com.dbit.javalabrunner.exceptions;

/**
 * Custom checked exception for division by zero (Module 4 & Lab #10).
 */
public class DivisionByZeroException extends Exception {
    public DivisionByZeroException(String message) {
        super(message);
    }

    public DivisionByZeroException(String message, Throwable cause) {
        super(message, cause);
    }
}
