package com.aws.anomaly.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Externalized configuration properties for CSV import and dashboard pagination.
 */
@Configuration
@ConfigurationProperties(prefix = "aws.csv")
public class CsvUploadProperties {

    private int maxRowsPerUpload = 50000;
    private int defaultPageSize = 10;

    public int getMaxRowsPerUpload() {
        return maxRowsPerUpload;
    }

    public void setMaxRowsPerUpload(int maxRowsPerUpload) {
        this.maxRowsPerUpload = maxRowsPerUpload;
    }

    public int getDefaultPageSize() {
        return defaultPageSize;
    }

    public void setDefaultPageSize(int defaultPageSize) {
        this.defaultPageSize = defaultPageSize;
    }
}
