package com.aws.anomaly.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Result summary returned after processing an uploaded weather CSV file.
 */
public class CsvUploadResultDto {

    private final String fileName;
    private final int totalRowsRead;
    private final int importedCount;
    private final int rejectedCount;
    private final List<String> rowErrors;

    public CsvUploadResultDto(String fileName, int totalRowsRead, int importedCount, int rejectedCount, List<String> rowErrors) {
        this.fileName = fileName;
        this.totalRowsRead = totalRowsRead;
        this.importedCount = importedCount;
        this.rejectedCount = rejectedCount;
        this.rowErrors = rowErrors == null ? Collections.emptyList() : new ArrayList<>(rowErrors);
    }

    public String getFileName() {
        return fileName;
    }

    public int getTotalRowsRead() {
        return totalRowsRead;
    }

    public int getImportedCount() {
        return importedCount;
    }

    public int getRejectedCount() {
        return rejectedCount;
    }

    public List<String> getRowErrors() {
        return Collections.unmodifiableList(rowErrors);
    }

    public boolean hasRowErrors() {
        return !rowErrors.isEmpty();
    }
}
