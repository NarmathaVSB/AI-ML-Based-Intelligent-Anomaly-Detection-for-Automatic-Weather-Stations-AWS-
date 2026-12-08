package com.aws.anomaly.service;

import com.aws.anomaly.dto.DashboardSummaryDto;
import com.aws.anomaly.model.UploadBatch;
import com.aws.anomaly.model.WeatherReading;
import com.aws.anomaly.repository.UploadBatchRepository;
import com.aws.anomaly.repository.WeatherReadingRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Query and summary service for imported weather readings.
 */
@Service
@Transactional(readOnly = true)
public class WeatherReadingService {

    private static final int MAX_PAGE_SIZE = 100;

    private final WeatherReadingRepository weatherReadingRepository;
    private final UploadBatchRepository uploadBatchRepository;

    public WeatherReadingService(WeatherReadingRepository weatherReadingRepository,
                                 UploadBatchRepository uploadBatchRepository) {
        this.weatherReadingRepository = weatherReadingRepository;
        this.uploadBatchRepository = uploadBatchRepository;
    }

    /**
     * Fetches paginated weather readings, optionally filtered by station ID.
     */
    public Page<WeatherReading> getReadings(String stationSearch, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        Pageable pageable = PageRequest.of(
                safePage,
                safeSize,
                Sort.by(Sort.Direction.DESC, "id")
        );

        if (stationSearch != null && !stationSearch.trim().isEmpty()) {
            return weatherReadingRepository.findByStationIdContainingIgnoreCase(stationSearch.trim(), pageable);
        }
        return weatherReadingRepository.findAll(pageable);
    }

    /**
     * Returns dashboard totals computed directly from MySQL.
     */
    public DashboardSummaryDto getDashboardSummary() {
        long totalRecords = weatherReadingRepository.count();
        long totalStations = weatherReadingRepository.countDistinctStations();
        long totalBatches = uploadBatchRepository.count();
        UploadBatch latestBatch = uploadBatchRepository.findTopByOrderByUploadedAtDesc().orElse(null);
        return new DashboardSummaryDto(totalRecords, totalStations, totalBatches, latestBatch);
    }
}
