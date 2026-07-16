package com.sportbike.marketplace.repository;

import com.sportbike.marketplace.entity.DisputeEvidence;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface DisputeEvidenceRepository extends JpaRepository<DisputeEvidence, UUID> {
    List<DisputeEvidence> findByDispute_IdOrderBySubmittedAtAsc(UUID disputeId);
}
