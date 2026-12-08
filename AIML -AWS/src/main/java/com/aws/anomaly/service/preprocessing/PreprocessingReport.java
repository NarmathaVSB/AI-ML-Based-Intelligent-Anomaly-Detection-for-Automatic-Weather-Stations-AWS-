package com.aws.anomaly.service.preprocessing;

import com.aws.anomaly.model.DataQualityStatus;
import com.aws.anomaly.model.PreprocessingFlag;

import java.util.EnumSet;
import java.util.Set;

/**
 * Mutable quality report collected during future Module 2 preprocessing stages.
 * Never deletes the underlying {@code WeatherReading}; instead records flags and status.
 */
public class PreprocessingReport {

    private final Set<PreprocessingFlag> flags = EnumSet.noneOf(PreprocessingFlag.class);
    private DataQualityStatus suggestedStatus = DataQualityStatus.VALID;

    public void addFlag(PreprocessingFlag flag, DataQualityStatus status) {
        flags.add(flag);
        if (status == DataQualityStatus.INVALID) {
            suggestedStatus = DataQualityStatus.INVALID;
        } else if (status == DataQualityStatus.DUPLICATE && suggestedStatus != DataQualityStatus.INVALID) {
            suggestedStatus = DataQualityStatus.DUPLICATE;
        } else if (status == DataQualityStatus.SUSPECT && suggestedStatus == DataQualityStatus.VALID) {
            suggestedStatus = DataQualityStatus.SUSPECT;
        }
    }

    public Set<PreprocessingFlag> getFlags() {
        return EnumSet.copyOf(flags);
    }

    public DataQualityStatus getSuggestedStatus() {
        return suggestedStatus;
    }
}
