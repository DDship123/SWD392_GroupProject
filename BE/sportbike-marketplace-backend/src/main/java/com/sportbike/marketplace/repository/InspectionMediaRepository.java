package com.sportbike.marketplace.repository;

import com.sportbike.marketplace.entity.InspectionMedia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface InspectionMediaRepository extends JpaRepository<InspectionMedia, UUID> {
    List<InspectionMedia> findByReport_Id(UUID reportId);
}
