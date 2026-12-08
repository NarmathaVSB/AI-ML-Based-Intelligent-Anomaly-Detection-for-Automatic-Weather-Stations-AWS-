package com.aws.anomaly.controller;

import com.aws.anomaly.config.CsvUploadProperties;
import com.aws.anomaly.dto.CsvUploadResultDto;
import com.aws.anomaly.dto.DashboardSummaryDto;
import com.aws.anomaly.model.WeatherReading;
import com.aws.anomaly.service.InvalidCsvException;
import com.aws.anomaly.service.WeatherCsvService;
import com.aws.anomaly.service.WeatherReadingService;
import com.aws.anomaly.service.preprocessing.DataPreprocessingPipeline;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;

/**
 * Web controller for Module 1 (Weather Data Collection Dashboard).
 * Delegates all CSV validation, parsing, and persistence to service classes.
 */
@Controller
public class WeatherDataController {

    private static final String SAMPLE_CSV_CONTENT = """
            station_id,timestamp,temperature,humidity,pressure,wind_speed,wind_direction,rainfall
            AWS001,2026-12-01 09:00:00,28.5,65,1012.5,3.2,180,0.0
            AWS001,2026-12-01 10:00:00,29.1,62,1012.2,4.1,190,0.0
            AWS001,2026-12-01 11:00:00,30.2,58,1011.8,5.0,200,0.2
            AWS002,2026-12-01 09:00:00,27.8,70,1013.0,2.5,160,0.0
            AWS002,2026-12-01 10:00:00,28.4,68,1012.8,3.0,170,0.5
            """;

    private final WeatherCsvService weatherCsvService;
    private final WeatherReadingService weatherReadingService;
    private final CsvUploadProperties csvUploadProperties;
    private final DataPreprocessingPipeline preprocessingPipeline;

    public WeatherDataController(WeatherCsvService weatherCsvService,
                                 WeatherReadingService weatherReadingService,
                                 CsvUploadProperties csvUploadProperties,
                                 DataPreprocessingPipeline preprocessingPipeline) {
        this.weatherCsvService = weatherCsvService;
        this.weatherReadingService = weatherReadingService;
        this.csvUploadProperties = csvUploadProperties;
        this.preprocessingPipeline = preprocessingPipeline;
    }

    /**
     * Renders the main dashboard with summary metrics, CSV upload form, and paginated weather readings.
     */
    @GetMapping("/")
    public String dashboard(@RequestParam(name = "search", required = false) String search,
                            @RequestParam(name = "page", defaultValue = "0") int page,
                            @RequestParam(name = "size", required = false) Integer size,
                            Model model) {
        int pageSize = (size != null) ? size : csvUploadProperties.getDefaultPageSize();
        Page<WeatherReading> readingsPage = weatherReadingService.getReadings(search, page, pageSize);
        DashboardSummaryDto summary = weatherReadingService.getDashboardSummary();

        model.addAttribute("summary", summary);
        model.addAttribute("readingsPage", readingsPage);
        model.addAttribute("search", search == null ? "" : search.trim());
        model.addAttribute("currentSize", pageSize);
        model.addAttribute("requiredHeaders", WeatherCsvService.REQUIRED_HEADERS);
        model.addAttribute("preprocessingStagesCount", preprocessingPipeline.getRegisteredStageCount());
        return "index";
    }

    /**
     * Handles weather CSV upload and delegates processing to {@link WeatherCsvService}.
     */
    @PostMapping("/upload")
    public String uploadWeatherCsv(@RequestParam("file") MultipartFile file,
                                   RedirectAttributes redirectAttributes) {
        try {
            CsvUploadResultDto result = weatherCsvService.importCsv(file);
            if (result.hasRowErrors()) {
                redirectAttributes.addFlashAttribute(
                        "warningMessage",
                        String.format("Imported %d of %d rows from '%s'. %d row(s) had validation errors.",
                                result.getImportedCount(),
                                result.getTotalRowsRead(),
                                result.getFileName(),
                                result.getRejectedCount())
                );
                redirectAttributes.addFlashAttribute("rowErrors", result.getRowErrors());
            } else {
                redirectAttributes.addFlashAttribute(
                        "successMessage",
                        String.format("Successfully imported %d weather reading(s) from '%s' into MySQL.",
                                result.getImportedCount(),
                                result.getFileName())
                );
            }
        } catch (InvalidCsvException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Unexpected error while processing CSV upload: " + ex.getMessage()
            );
        }
        return "redirect:/";
    }

    /**
     * Provides a ready-to-use sample CSV file download for quick testing.
     */
    @GetMapping("/sample-csv")
    public ResponseEntity<byte[]> downloadSampleCsv() {
        byte[] content = SAMPLE_CSV_CONTENT.getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"sample_weather_data.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(content);
    }
}
