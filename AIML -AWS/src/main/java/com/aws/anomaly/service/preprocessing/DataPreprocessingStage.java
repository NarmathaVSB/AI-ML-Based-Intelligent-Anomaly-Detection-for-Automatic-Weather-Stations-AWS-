package com.aws.anomaly.service.preprocessing;

import com.aws.anomaly.model.WeatherReading;

/**
 * Contract for a single stage in the Module 2 Data Preprocessing Pipeline.
 * <p>
 * Future implementations will handle:
 * <ul>
 *     <li>Missing-value detection</li>
 *     <li>Duplicate record detection</li>
 *     <li>Data type conversion verification</li>
 *     <li>Invalid-value identification</li>
 *     <li>Non-destructive data cleaning while preserving {@code rawPayload}</li>
 * </ul>
 */
public interface DataPreprocessingStage {

    /**
     * Evaluates a raw reading and attaches quality flags to the {@link PreprocessingReport}.
     * Implementations must NEVER delete suspicious readings.
     */
    void inspect(WeatherReading reading, PreprocessingReport report);

    /**
     * Human-readable stage name for logging and auditability.
     */
    String getStageName();
}
