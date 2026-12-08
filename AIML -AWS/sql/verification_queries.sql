-- ============================================================================
-- SQL Verification Queries for Module 1 (Weather Data Collection)
-- Database: aws_anomaly_db (XAMPP MySQL / phpMyAdmin)
-- ============================================================================

-- 1. Optional manual database creation (Spring Boot also auto-creates it on startup)
CREATE DATABASE IF NOT EXISTS aws_anomaly_db;
USE aws_anomaly_db;

-- 2. Verify tables created by Spring Data JPA / Hibernate
SHOW TABLES;

-- 3. Verify total imported weather records
SELECT COUNT(*) AS total_imported_records
FROM weather_readings;

-- 4. Inspect imported weather readings and Module 2 preservation columns
SELECT
    id,
    station_id,
    reading_timestamp,
    temperature,
    humidity,
    pressure,
    wind_speed,
    wind_direction,
    rainfall,
    quality_status,
    quality_flags,
    is_preprocessed,
    source_row_number,
    imported_at
FROM weather_readings
ORDER BY id DESC;

-- 5. Verify raw payload preservation
SELECT id, station_id, raw_payload
FROM weather_readings
LIMIT 20;

-- 6. Check CSV upload batch history
SELECT
    id,
    file_name,
    total_rows,
    imported_rows,
    rejected_rows,
    status,
    uploaded_at
FROM upload_batches
ORDER BY uploaded_at DESC;

-- 7. Count readings grouped by weather station
SELECT station_id, COUNT(*) AS reading_count
FROM weather_readings
GROUP BY station_id
ORDER BY station_id;
