package com.aws.anomaly.service;

import com.aws.anomaly.config.CsvUploadProperties;
import com.aws.anomaly.dto.CsvUploadResultDto;
import com.aws.anomaly.model.DataQualityStatus;
import com.aws.anomaly.model.UploadBatch;
import com.aws.anomaly.model.WeatherReading;
import com.aws.anomaly.repository.UploadBatchRepository;
import com.aws.anomaly.repository.WeatherReadingRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PushbackReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Module 1 Service: Validates, parses, and persists Automatic Weather Station (AWS) CSV uploads
 * using Apache Commons CSV while preserving raw data for Module 2 preprocessing.
 */
@Service
public class WeatherCsvService {

    public static final List<String> REQUIRED_HEADERS = List.of(
            "station_id",
            "timestamp",
            "temperature",
            "humidity",
            "pressure",
            "wind_speed",
            "wind_direction",
            "rainfall"
    );

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "text/csv",
            "application/csv",
            "application/vnd.ms-excel",
            "text/plain",
            "application/octet-stream"
    );

    private static final List<DateTimeFormatter> TIMESTAMP_FORMATTERS = List.of(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ISO_LOCAL_DATE_TIME,
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
    );

    private final WeatherReadingRepository weatherReadingRepository;
    private final UploadBatchRepository uploadBatchRepository;
    private final CsvUploadProperties csvUploadProperties;

    public WeatherCsvService(WeatherReadingRepository weatherReadingRepository,
                             UploadBatchRepository uploadBatchRepository,
                             CsvUploadProperties csvUploadProperties) {
        this.weatherReadingRepository = weatherReadingRepository;
        this.uploadBatchRepository = uploadBatchRepository;
        this.csvUploadProperties = csvUploadProperties;
    }

    /**
     * Validates and imports a weather CSV file into MySQL.
     */
    @Transactional
    public CsvUploadResultDto importCsv(MultipartFile file) {
        validateFileMetadata(file);

        String originalFileName = sanitizeFileName(file.getOriginalFilename());
        List<WeatherReading> validReadings = new ArrayList<>();
        List<String> rowErrors = new ArrayList<>();
        int totalRows = 0;

        try (BufferedReader reader = createBomAwareUtf8Reader(file);
             CSVParser parser = CSVFormat.DEFAULT.builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setIgnoreHeaderCase(true)
                     .setTrim(true)
                     .setIgnoreEmptyLines(true)
                     .build()
                     .parse(reader)) {

            validateHeaders(parser.getHeaderNames());

            for (CSVRecord record : parser) {
                totalRows++;
                if (totalRows > csvUploadProperties.getMaxRowsPerUpload()) {
                    throw new InvalidCsvException(
                            "CSV exceeds the maximum allowed limit of "
                                    + csvUploadProperties.getMaxRowsPerUpload() + " rows per upload.");
                }

                try {
                    WeatherReading reading = mapAndValidateRecord(record);
                    validReadings.add(reading);
                } catch (IllegalArgumentException ex) {
                    rowErrors.add("Row " + record.getRecordNumber() + ": " + ex.getMessage());
                }
            }
        } catch (InvalidCsvException ex) {
            throw ex;
        } catch (IOException | IllegalStateException ex) {
            throw new InvalidCsvException("Unable to read CSV file. Please verify it is a valid UTF-8 CSV.", ex);
        }

        if (totalRows == 0) {
            throw new InvalidCsvException("The uploaded CSV file contains headers but no weather data rows.");
        }

        if (validReadings.isEmpty()) {
            String previewErrors = rowErrors.stream().limit(5).collect(Collectors.joining(" | "));
            throw new InvalidCsvException(
                    "No valid weather records were found in '" + originalFileName + "'. Errors: " + previewErrors);
        }

        String batchStatus = rowErrors.isEmpty() ? "SUCCESS" : "PARTIAL_SUCCESS";
        UploadBatch batch = uploadBatchRepository.save(
                new UploadBatch(originalFileName, totalRows, validReadings.size(), rowErrors.size(), batchStatus)
        );

        for (WeatherReading reading : validReadings) {
            reading.setUploadBatch(batch);
        }
        weatherReadingRepository.saveAll(validReadings);

        return new CsvUploadResultDto(
                originalFileName,
                totalRows,
                validReadings.size(),
                rowErrors.size(),
                rowErrors
        );
    }

    private void validateFileMetadata(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidCsvException("Please select a non-empty CSV file to upload.");
        }

        String fileName = file.getOriginalFilename();
        if (fileName == null || !fileName.toLowerCase(Locale.ROOT).endsWith(".csv")) {
            throw new InvalidCsvException("Invalid file format. Only .csv files are accepted.");
        }

        String contentType = file.getContentType();
        if (contentType != null && !contentType.isBlank()) {
            String normalizedType = contentType.toLowerCase(Locale.ROOT).split(";")[0].trim();
            if (!ALLOWED_CONTENT_TYPES.contains(normalizedType)) {
                throw new InvalidCsvException("Unsupported file content type '" + normalizedType + "'. Only CSV files are allowed.");
            }
        }
    }

    private BufferedReader createBomAwareUtf8Reader(MultipartFile file) throws IOException {
        PushbackReader pushbackReader = new PushbackReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8), 1);
        int firstChar = pushbackReader.read();
        if (firstChar != -1 && firstChar != '\uFEFF') {
            pushbackReader.unread(firstChar);
        }
        return new BufferedReader(pushbackReader);
    }

    private void validateHeaders(List<String> actualHeaders) {
        if (actualHeaders == null || actualHeaders.isEmpty()) {
            throw new InvalidCsvException("CSV file is missing a header row.");
        }

        Set<String> normalizedHeaders = actualHeaders.stream()
                .map(h -> h == null ? "" : h.replace("\uFEFF", "").trim().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());

        List<String> missingColumns = REQUIRED_HEADERS.stream()
                .filter(required -> !normalizedHeaders.contains(required))
                .toList();

        if (!missingColumns.isEmpty()) {
            throw new InvalidCsvException(
                    "Invalid CSV headers. Missing required column(s): "
                            + String.join(", ", missingColumns)
                            + ". Expected columns: " + String.join(", ", REQUIRED_HEADERS));
        }
    }

    private WeatherReading mapAndValidateRecord(CSVRecord record) {
        String stationId = getRequiredValue(record, "station_id");
        if (stationId.length() > 50) {
            throw new IllegalArgumentException("station_id exceeds 50 characters");
        }

        LocalDateTime timestamp = parseRequiredTimestamp(getRequiredValue(record, "timestamp"));
        Double temperature = parseRequiredDouble(record, "temperature");
        Double humidity = parseRequiredDouble(record, "humidity");
        Double pressure = parseRequiredDouble(record, "pressure");
        Double windSpeed = parseRequiredDouble(record, "wind_speed");
        Double windDirection = parseRequiredDouble(record, "wind_direction");
        Double rainfall = parseRequiredDouble(record, "rainfall");

        WeatherReading reading = new WeatherReading();
        reading.setStationId(stationId);
        reading.setReadingTimestamp(timestamp);
        reading.setTemperature(temperature);
        reading.setHumidity(humidity);
        reading.setPressure(pressure);
        reading.setWindSpeed(windSpeed);
        reading.setWindDirection(windDirection);
        reading.setRainfall(rainfall);

        // Preserve raw CSV row verbatim for Module 2 auditability
        reading.setRawPayload(buildRawPayload(record));
        reading.setQualityStatus(DataQualityStatus.RAW_UNPROCESSED);
        reading.setPreprocessed(false);
        reading.setSourceRowNumber((int) record.getRecordNumber());

        return reading;
    }

    private String getRequiredValue(CSVRecord record, String columnName) {
        if (!record.isMapped(columnName)) {
            throw new IllegalArgumentException("missing column '" + columnName + "'");
        }
        String value = record.get(columnName);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("required field '" + columnName + "' is empty");
        }
        return value.trim();
    }

    private Double parseRequiredDouble(CSVRecord record, String columnName) {
        String raw = getRequiredValue(record, columnName);
        try {
            double parsed = Double.parseDouble(raw);
            if (!Double.isFinite(parsed)) {
                throw new IllegalArgumentException("field '" + columnName + "' must be a finite number");
            }
            return parsed;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("field '" + columnName + "' has invalid numeric value '" + raw + "'");
        }
    }

    private LocalDateTime parseRequiredTimestamp(String rawTimestamp) {
        for (DateTimeFormatter formatter : TIMESTAMP_FORMATTERS) {
            try {
                return LocalDateTime.parse(rawTimestamp, formatter);
            } catch (DateTimeParseException ignored) {
                // Try next supported timestamp pattern
            }
        }
        throw new IllegalArgumentException(
                "invalid timestamp '" + rawTimestamp + "' (expected format: yyyy-MM-dd HH:mm:ss)");
    }

    private String buildRawPayload(CSVRecord record) {
        return REQUIRED_HEADERS.stream()
                .map(col -> col + "=" + (record.isMapped(col) ? record.get(col) : ""))
                .collect(Collectors.joining(", "));
    }

    private String sanitizeFileName(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return "uploaded.csv";
        }
        int lastSlash = Math.max(fileName.lastIndexOf('/'), fileName.lastIndexOf('\\'));
        return lastSlash >= 0 ? fileName.substring(lastSlash + 1) : fileName;
    }
}
