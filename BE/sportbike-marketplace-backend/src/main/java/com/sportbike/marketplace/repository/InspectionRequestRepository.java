package com.sportbike.marketplace.repository;

import com.sportbike.marketplace.entity.InspectionRequest;
import com.sportbike.marketplace.enums.InspectionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface InspectionRequestRepository extends JpaRepository<InspectionRequest, UUID> {
    Page<InspectionRequest> findByRequester_IdOrInspector_Id(UUID requesterId, UUID inspectorId, Pageable pageable);
    Page<InspectionRequest> findByStatus(InspectionStatus status, Pageable pageable);
    boolean existsByListing_IdAndStatus(UUID listingId, InspectionStatus status);
}
