package com.sportbike.marketplace.repository;

import com.sportbike.marketplace.entity.ViolationReport;
import com.sportbike.marketplace.enums.ReportStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ViolationReportRepository extends JpaRepository<ViolationReport, UUID> {
    Page<ViolationReport> findByStatus(ReportStatus status, Pageable pageable);
    Page<ViolationReport> findByReporter_Id(UUID reporterId, Pageable pageable);
}
