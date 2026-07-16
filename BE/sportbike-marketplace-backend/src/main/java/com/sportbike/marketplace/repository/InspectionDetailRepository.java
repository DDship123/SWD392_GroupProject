package com.sportbike.marketplace.repository;

import com.sportbike.marketplace.entity.InspectionDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface InspectionDetailRepository extends JpaRepository<InspectionDetail, UUID> {
    List<InspectionDetail> findByReport_Id(UUID reportId);
}
