package com.aws.anomaly.dto;

import com.aws.anomaly.model.UploadBatch;

/**
 * Aggregated metrics displayed on the Module 1 dashboard header cards.
 */
public class DashboardSummaryDto {

    private final long totalImportedRecords;
    private final long totalStations;
    private final long totalUploadBatches;
    private final UploadBatch latestBatch;

    public DashboardSummaryDto(long totalImportedRecords, long totalStations, long totalUploadBatches, UploadBatch latestBatch) {
        this.totalImportedRecords = totalImportedRecords;
        this.totalStations = totalStations;
        this.totalUploadBatches = totalUploadBatches;
        this.latestBatch = latestBatch;
    }

    public long getTotalImportedRecords() {
        return totalImportedRecords;
    }

    public long getTotalStations() {
        return totalStations;
    }

    public long getTotalUploadBatches() {
        return totalUploadBatches;
    }

    public UploadBatch getLatestBatch() {
        return latestBatch;
    }
}
