package com.sportbike.marketplace.repository;

import com.sportbike.marketplace.entity.InspectionReport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface InspectionReportRepository extends JpaRepository<InspectionReport, UUID> {
    Optional<InspectionReport> findByRequest_Id(UUID requestId);
}
