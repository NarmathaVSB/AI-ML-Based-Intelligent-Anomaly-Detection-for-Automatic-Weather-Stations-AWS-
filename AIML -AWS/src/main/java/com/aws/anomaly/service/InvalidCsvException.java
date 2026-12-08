package com.aws.anomaly.service;

/**
 * Thrown when an uploaded weather CSV file fails format, header, or data validation.
 */
public class InvalidCsvException extends RuntimeException {

    public InvalidCsvException(String message) {
        super(message);
    }

    public InvalidCsvException(String message, Throwable cause) {
        super(message, cause);
    }
}
