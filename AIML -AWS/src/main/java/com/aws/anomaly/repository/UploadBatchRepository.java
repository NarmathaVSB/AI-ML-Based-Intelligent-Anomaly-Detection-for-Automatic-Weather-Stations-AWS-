package com.aws.anomaly.repository;

import com.aws.anomaly.model.UploadBatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Spring Data JPA repository for {@link UploadBatch} audit records.
 */
public interface UploadBatchRepository extends JpaRepository<UploadBatch, Long> {

    Optional<UploadBatch> findTopByOrderByUploadedAtDesc();
}
