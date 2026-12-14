# AI/ML-Based Intelligent Anomaly Detection for Automatic Weather Stations (AWS)

A Spring Boot & MySQL web application designed to collect, validate, preserve, and analyze Automatic Weather Station (AWS) sensor readings for intelligent anomaly detection.

## Project Roadmap

The full system follows a hybrid anomaly detection pipeline:
1. **Module 1 – Weather Data Collection** *(Implemented)*
2. **Module 2 – Data Preprocessing** *(Implemented — non-destructive quality flags, cleaning, and raw payload preservation)*
3. **Rule-Based Validation, Temporal Anomaly Detection, Isolation Forest ML & Explainable Anomaly Classification** *(Planned for subsequent stages)*

---

## Technology Stack

- **Language:** Java 24
- **Backend:** Spring Boot 3.5.16 (Spring Web, Spring Data JPA / Hibernate, Bean Validation)
- **Build Tool:** Apache Maven (`3.9.x`)
- **Database:** MySQL (via XAMPP) / phpMyAdmin
- **Frontend:** HTML5, CSS3, Bootstrap 5, JavaScript, Thymeleaf
- **CSV Processing:** Apache Commons CSV (`1.12.0`)
- **IDE:** Visual Studio Code

---

## Project Package Structure

```text
src/main/java/com/aws/anomaly/
├── AwsAnomalyDetectionApplication.java      # Spring Boot application entry point
├── config/
│   ├── CsvUploadProperties.java             # Externalized CSV & pagination settings
│   └── GlobalExceptionHandler.java          # Friendly file-size & upload error handling
├── controller/
│   └── WeatherDataController.java           # Dashboard, CSV upload, and sample CSV routes
├── dto/
│   ├── CsvUploadResultDto.java              # Import summary & row validation errors
│   ├── DashboardSummaryDto.java             # Database totals & quality counts for dashboard cards
│   └── PreprocessingSummaryDto.java         # Module 2 preprocessing execution summary
├── model/
│   ├── DataQualityStatus.java               # Lifecycle states (RAW_UNPROCESSED -> VALID/SUSPECT/...)
│   ├── PreprocessingFlag.java               # Module 2 flags (MISSING_VALUE, DUPLICATE_RECORD, etc.)
│   ├── UploadBatch.java                     # Audit log of each CSV upload
│   └── WeatherReading.java                  # Weather reading entity + rawPayload & cleaned_* columns
├── repository/
│   ├── UploadBatchRepository.java           # Spring Data JPA repo for upload batches
│   └── WeatherReadingRepository.java        # Search, status filter, pagination, and count queries
└── service/
    ├── InvalidCsvException.java             # Domain exception for invalid CSV inputs
    ├── WeatherCsvService.java               # Apache Commons CSV parser & validator
    ├── WeatherReadingService.java           # Query & dashboard aggregation service
    └── preprocessing/                       # Module 2 preprocessing stages & cleaning
        ├── DataCleaningService.java
        ├── DataPreprocessingPipeline.java
        ├── DataPreprocessingStage.java
        ├── DataTypeNormalizationStage.java
        ├── DuplicateRecordDetectionStage.java
        ├── InvalidValueDetectionStage.java
        ├── MissingValueDetectionStage.java
        ├── PreprocessingReport.java
        └── WeatherSensorSchema.java
```

---

## Module 1 & Module 2 Features

### Module 1 – Weather Data Collection
- Responsive Bootstrap 5 dashboard with KPI cards, upload form, search by `station_id`, and pagination.
- Strict `.csv` file validation (both client-side and server-side).
- Header and data-type validation using **Apache Commons CSV** (with UTF-8 BOM support).
- Required CSV columns:
  `station_id, timestamp, temperature, humidity, pressure, wind_speed, wind_direction, rainfall`
- Sample CSV download (`sample-data/sample_weather_data.csv` or `/sample-csv` endpoint).
- Preserves raw CSV payload (`raw_payload`) and sets `quality_status = RAW_UNPROCESSED`.

### Module 2 – Data Preprocessing (Non-Destructive)
- **Missing-Value Detection:** Flags `null` fields and AWS sentinel codes (`-999`, `-9999`, `9999`).
- **Duplicate Record Detection:** Identifies duplicate `(station_id, reading_timestamp)` entries while keeping the earliest reading primary and preserving duplicates for auditability.
- **Data Type Conversion & Normalization:** Normalizes `station_id` casing/whitespace and validates finite numeric values without altering `raw_payload`.
- **Invalid-Value Identification:** Flags physically impossible values (`INVALID`) and extreme readings (`SUSPECT`) using meteorological bounds.
- **Non-Destructive Data Cleaning:** Populates `cleaned_*` columns (imputing missing/invalid fields using station or dataset averages) and records human-readable `cleaning_notes` while **never deleting** suspicious raw readings.
- Test CSV included at `sample-data/sample_preprocessing_test.csv` (or `/sample-preprocessing-csv` endpoint).

---

## Setup & Running in VS Code (Windows)

### 1. Start MySQL via XAMPP
1. Open **XAMPP Control Panel**.
2. Click **Start** next to **Apache** (for phpMyAdmin) and **MySQL**.
3. Open `http://localhost/phpmyadmin` in your browser.
   - Default credentials used in `src/main/resources/application.properties`:
     - Host: `localhost`, Port: `3306`
     - Database: `aws_anomaly_db` *(automatically created on startup if it does not exist)*
     - Username: `root`, Password: *(empty)*
   - If your MySQL has a custom password, set environment variables before running instead of committing passwords:
     - **Command Prompt (`cmd.exe`):**
       ```bat
       set DB_USERNAME=root
       set DB_PASSWORD=your_password
       ```
     - **PowerShell:**
       ```powershell
       $env:DB_USERNAME = "root"
       $env:DB_PASSWORD = "your_password"
       ```

### 2. Verify Java 24 in VS Code Terminal
- **Command Prompt (`cmd.exe`):**
  ```bat
  set JAVA_HOME=C:\Program Files\Java\jdk-24
  set Path=%JAVA_HOME%\bin;%Path%
  java -version
  ```
- **PowerShell:**
  ```powershell
  $env:JAVA_HOME = "C:\Program Files\Java\jdk-24"
  $env:Path = "$env:JAVA_HOME\bin;$env:Path"
  java -version
  ```

### 3. Build, Test, and Run
Using the included Maven Wrapper (`mvnw.cmd` — no global Maven install required):
```bat
mvnw.cmd test
mvnw.cmd spring-boot:run
```
Or run `AwsAnomalyDetectionApplication.java` directly from VS Code using the **Run Java** button (ensure Project JDK is set to **Java 24** in VS Code).

### Troubleshooting `Access denied for user 'root'@'localhost'` (SQL Error 1045)
1. **Password configured on MySQL `root`:** Run `set DB_PASSWORD=your_password` (in `cmd.exe`) or `$env:DB_PASSWORD="your_password"` (in PowerShell) before starting Spring Boot.
2. **Standalone MySQL service conflict on port 3306:** If you have both standalone MySQL Server and XAMPP installed, check **XAMPP Control Panel** to see which port XAMPP MySQL is using (e.g., `3306` vs `3307`). If XAMPP MySQL is on `3307`, run `set DB_PORT=3307` before `mvnw.cmd spring-boot:run`.

### 4. Open in Browser
Navigate to:
```text
http://localhost:8080
```
Upload `sample-data/sample_weather_data.csv` (or click **Download Sample CSV** on the dashboard) and verify records appear in both the dashboard table and phpMyAdmin (`aws_anomaly_db.weather_readings`).

---

## SQL Verification

See [`sql/verification_queries.sql`](sql/verification_queries.sql) for ready-to-run queries in phpMyAdmin.
