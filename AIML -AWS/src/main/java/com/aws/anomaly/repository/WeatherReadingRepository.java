package com.aws.anomaly.repository;
import com.aws.anomaly.model.WeatherReading;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

/**
 * Spring Data JPA repository for {@link WeatherReading} records.
 */
public interface WeatherReadingRepository extends JpaRepository<WeatherReading, Long> {

    /**
     * Searches readings by station ID (case-insensitive substring match) with pagination.
     */
    Page<WeatherReading> findByStationIdContainingIgnoreCase(String stationId, Pageable pageable);

    /**
     * Counts distinct weather stations present in the database.
     */
    @Query("SELECT COUNT(DISTINCT w.stationId) FROM WeatherReading w")
    long countDistinctStations();

    /**
     * Retrieves all unprocessed readings for future Module 2 preprocessing batches.
     */
    List<WeatherReading> findByPreprocessedFalse();

    /**
     * Checks if a reading already exists for a given station and timestamp (Module 2 duplicate detection hook).
     */
    @Query("SELECT COUNT(w) > 0 FROM WeatherReading w WHERE w.stationId = :stationId AND w.readingTimestamp = :timestamp")
    boolean existsByStationAndTimestamp(@Param("stationId") String stationId,
                                        @Param("timestamp") java.time.LocalDateTime timestamp);
}
