package com.aws.anomaly.service.preprocessing;

import com.aws.anomaly.model.WeatherReading;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * Architectural skeleton for Module 2 (Data Preprocessing).
 * <p>
 * Currently inactive during Module 1 so imported records remain in
 * {@code RAW_UNPROCESSED} state with their original {@code rawPayload} preserved.
 * When Module 2 is implemented, {@link DataPreprocessingStage} beans will be
 * executed sequentially here without deleting suspicious readings.
 */
@Service
public class DataPreprocessingPipeline {

    private final List<DataPreprocessingStage> stages;

    public DataPreprocessingPipeline(List<DataPreprocessingStage> stages) {
        this.stages = stages == null ? Collections.emptyList() : stages;
    }

    public int getRegisteredStageCount() {
        return stages.size();
    }

    /**
     * Hook reserved for Module 2 execution.
     */
    public PreprocessingReport evaluate(WeatherReading reading) {
        PreprocessingReport report = new PreprocessingReport();
        for (DataPreprocessingStage stage : stages) {
            stage.inspect(reading, report);
        }
        return report;
    }
}
