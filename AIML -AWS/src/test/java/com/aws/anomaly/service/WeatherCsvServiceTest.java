package com.aws.anomaly.service;

import com.aws.anomaly.dto.CsvUploadResultDto;
import com.aws.anomaly.model.DataQualityStatus;
import com.aws.anomaly.model.WeatherReading;
import com.aws.anomaly.repository.UploadBatchRepository;
import com.aws.anomaly.repository.WeatherReadingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class WeatherCsvServiceTest {

    @Autowired
    private WeatherCsvService weatherCsvService;

    @Autowired
    private WeatherReadingRepository weatherReadingRepository;

    @Autowired
    private UploadBatchRepository uploadBatchRepository;

    @BeforeEach
    void cleanDatabase() {
        weatherReadingRepository.deleteAll();
        uploadBatchRepository.deleteAll();
    }

    @Test
    void shouldImportValidSampleCsvAndPreserveRawState() {
        String csv = """
                station_id,timestamp,temperature,humidity,pressure,wind_speed,wind_direction,rainfall
                AWS001,2026-12-01 09:00:00,28.5,65,1012.5,3.2,180,0.0
                AWS001,2026-12-01 10:00:00,29.1,62,1012.2,4.1,190,0.0
                AWS001,2026-12-01 11:00:00,30.2,58,1011.8,5.0,200,0.2
                AWS002,2026-12-01 09:00:00,27.8,70,1013.0,2.5,160,0.0
                AWS002,2026-12-01 10:00:00,28.4,68,1012.8,3.0,170,0.5
                """;

        MockMultipartFile file = new MockMultipartFile(
                "file", "sample.csv", "text/csv", csv.getBytes(StandardCharsets.UTF_8));

        CsvUploadResultDto result = weatherCsvService.importCsv(file);

        assertThat(result.getTotalRowsRead()).isEqualTo(5);
        assertThat(result.getImportedCount()).isEqualTo(5);
        assertThat(result.getRejectedCount()).isZero();

        List<WeatherReading> saved = weatherReadingRepository.findAll();
        assertThat(saved).hasSize(5);
        assertThat(saved).allSatisfy(reading -> {
            assertThat(reading.getQualityStatus()).isEqualTo(DataQualityStatus.RAW_UNPROCESSED);
            assertThat(reading.isPreprocessed()).isFalse();
            assertThat(reading.getRawPayload()).contains("station_id=");
        });
    }

    @Test
    void shouldRejectNonCsvFile() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "weather.txt", "text/plain", "hello".getBytes(StandardCharsets.UTF_8));

        assertThatThrownBy(() -> weatherCsvService.importCsv(file))
                .isInstanceOf(InvalidCsvException.class)
                .hasMessageContaining("Only .csv files are accepted");
    }

    @Test
    void shouldRejectCsvWithMissingRequiredHeaders() {
        String csv = """
                station_id,timestamp,temperature,humidity
                AWS001,2026-12-01 09:00:00,28.5,65
                """;
        MockMultipartFile file = new MockMultipartFile(
                "file", "bad_headers.csv", "text/csv", csv.getBytes(StandardCharsets.UTF_8));

        assertThatThrownBy(() -> weatherCsvService.importCsv(file))
                .isInstanceOf(InvalidCsvException.class)
                .hasMessageContaining("Missing required column(s)")
                .hasMessageContaining("pressure");
    }

    @Test
    void shouldPreserveSuspiciousNumericValuesWhileRejectingMalformedTypes() {
        String csv = "\uFEFF" + """
                station_id,timestamp,temperature,humidity,pressure,wind_speed,wind_direction,rainfall
                AWS001,2026-12-01 09:00:00,155.0,120,1012.5,3.2,180,0.0
                AWS002,2026-12-01 10:00:00,not_a_number,68,1012.8,3.0,170,0.5
                """;
        MockMultipartFile file = new MockMultipartFile(
                "file", "mixed.csv", "text/csv", csv.getBytes(StandardCharsets.UTF_8));

        CsvUploadResultDto result = weatherCsvService.importCsv(file);

        assertThat(result.getImportedCount()).isEqualTo(1);
        assertThat(result.getRejectedCount()).isEqualTo(1);
        assertThat(result.getRowErrors().get(0)).contains("temperature");

        List<WeatherReading> saved = weatherReadingRepository.findAll();
        assertThat(saved).hasSize(1);
        assertThat(saved.get(0).getTemperature()).isEqualTo(155.0);
        assertThat(saved.get(0).getQualityStatus()).isEqualTo(DataQualityStatus.RAW_UNPROCESSED);
    }
}
