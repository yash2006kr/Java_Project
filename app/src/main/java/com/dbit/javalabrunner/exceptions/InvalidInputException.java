package com.dbit.javalabrunner.exceptions;

/**
 * Custom exception for invalid or empty user inputs (Module 4).
 */
public class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}
