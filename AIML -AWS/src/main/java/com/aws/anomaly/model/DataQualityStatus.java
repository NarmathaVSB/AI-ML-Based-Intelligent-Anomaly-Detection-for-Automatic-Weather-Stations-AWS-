package com.aws.anomaly.model;

/**
 * Represents the data quality lifecycle state of a weather reading.
 * Module 1 stores records as {@link #RAW_UNPROCESSED}.
 * Module 2 (Data Preprocessing) will transition records to {@link #VALID},
 * {@link #SUSPECT}, {@link #INVALID}, or {@link #DUPLICATE} without deleting raw rows.
 */
public enum DataQualityStatus {
    RAW_UNPROCESSED,
    VALID,
    SUSPECT,
    INVALID,
    DUPLICATE
}
