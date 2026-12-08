package com.aws.anomaly.model;

/**
 * Fine-grained preprocessing flags prepared for Module 2 (Data Preprocessing).
 * Multiple flags can be attached to a single {@link WeatherReading} so suspicious
 * or faulty sensor readings are preserved and auditable for downstream ML detection.
 */
public enum PreprocessingFlag {
    MISSING_VALUE,
    DUPLICATE_RECORD,
    TYPE_CONVERSION_WARNING,
    INVALID_VALUE_RANGE,
    CLEANED_IMPUTED
}
