package com.aws.anomaly.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Entity representing a single raw weather observation imported from an Automatic Weather Station (AWS) CSV.
 * <p>
 * Preserves the original reading alongside Module 2 preprocessing metadata ({@code rawPayload},
 * {@code qualityStatus}, {@code qualityFlags}, {@code preprocessed}) so suspicious readings are never
 * silently discarded.
 */
@Entity
@Table(
    name = "weather_readings",
    indexes = {
        @Index(name = "idx_weather_station_id", columnList = "station_id"),
        @Index(name = "idx_weather_timestamp", columnList = "reading_timestamp"),
        @Index(name = "idx_weather_quality_status", columnList = "quality_status")
    }
)
public class WeatherReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "station_id", nullable = false, length = 50)
    private String stationId;

    @Column(name = "reading_timestamp", nullable = false)
    private LocalDateTime readingTimestamp;

    @Column(name = "temperature", nullable = false)
    private Double temperature;

    @Column(name = "humidity", nullable = false)
    private Double humidity;

    @Column(name = "pressure", nullable = false)
    private Double pressure;

    @Column(name = "wind_speed", nullable = false)
    private Double windSpeed;

    @Column(name = "wind_direction", nullable = false)
    private Double windDirection;

    @Column(name = "rainfall", nullable = false)
    private Double rainfall;

    // -------------------------------------------------------------------------
    // Module 2 Architectural Fields: Raw Data Preservation & Quality Flags
    // -------------------------------------------------------------------------

    @Column(name = "raw_payload", columnDefinition = "TEXT")
    private String rawPayload;

    @Enumerated(EnumType.STRING)
    @Column(name = "quality_status", nullable = false, length = 30)
    private DataQualityStatus qualityStatus = DataQualityStatus.RAW_UNPROCESSED;

    @Column(name = "quality_flags", length = 500)
    private String qualityFlags;

    @Column(name = "is_preprocessed", nullable = false)
    private boolean preprocessed = false;

    @Column(name = "source_row_number")
    private Integer sourceRowNumber;

    @Column(name = "imported_at", nullable = false)
    private LocalDateTime importedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id")
    private UploadBatch uploadBatch;

    public WeatherReading() {
    }

    @PrePersist
    protected void onCreate() {
        if (this.importedAt == null) {
            this.importedAt = LocalDateTime.now();
        }
        if (this.qualityStatus == null) {
            this.qualityStatus = DataQualityStatus.RAW_UNPROCESSED;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStationId() {
        return stationId;
    }

    public void setStationId(String stationId) {
        this.stationId = stationId;
    }

    public LocalDateTime getReadingTimestamp() {
        return readingTimestamp;
    }

    public void setReadingTimestamp(LocalDateTime readingTimestamp) {
        this.readingTimestamp = readingTimestamp;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Double getHumidity() {
        return humidity;
    }

    public void setHumidity(Double humidity) {
        this.humidity = humidity;
    }

    public Double getPressure() {
        return pressure;
    }

    public void setPressure(Double pressure) {
        this.pressure = pressure;
    }

    public Double getWindSpeed() {
        return windSpeed;
    }

    public void setWindSpeed(Double windSpeed) {
        this.windSpeed = windSpeed;
    }

    public Double getWindDirection() {
        return windDirection;
    }

    public void setWindDirection(Double windDirection) {
        this.windDirection = windDirection;
    }

    public Double getRainfall() {
        return rainfall;
    }

    public void setRainfall(Double rainfall) {
        this.rainfall = rainfall;
    }

    public String getRawPayload() {
        return rawPayload;
    }

    public void setRawPayload(String rawPayload) {
        this.rawPayload = rawPayload;
    }

    public DataQualityStatus getQualityStatus() {
        return qualityStatus;
    }

    public void setQualityStatus(DataQualityStatus qualityStatus) {
        this.qualityStatus = qualityStatus;
    }

    public String getQualityFlags() {
        return qualityFlags;
    }

    public void setQualityFlags(String qualityFlags) {
        this.qualityFlags = qualityFlags;
    }

    public boolean isPreprocessed() {
        return preprocessed;
    }

    public void setPreprocessed(boolean preprocessed) {
        this.preprocessed = preprocessed;
    }

    public Integer getSourceRowNumber() {
        return sourceRowNumber;
    }

    public void setSourceRowNumber(Integer sourceRowNumber) {
        this.sourceRowNumber = sourceRowNumber;
    }

    public LocalDateTime getImportedAt() {
        return importedAt;
    }

    public void setImportedAt(LocalDateTime importedAt) {
        this.importedAt = importedAt;
    }

    public UploadBatch getUploadBatch() {
        return uploadBatch;
    }

    public void setUploadBatch(UploadBatch uploadBatch) {
        this.uploadBatch = uploadBatch;
    }
}
