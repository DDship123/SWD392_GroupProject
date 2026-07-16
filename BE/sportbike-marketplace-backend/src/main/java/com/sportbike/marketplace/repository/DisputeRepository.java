package com.sportbike.marketplace.repository;

import com.sportbike.marketplace.entity.Dispute;
import com.sportbike.marketplace.enums.DisputeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface DisputeRepository extends JpaRepository<Dispute, UUID> {
    Optional<Dispute> findByOrder_Id(UUID orderId);
    Page<Dispute> findByStatus(DisputeStatus status, Pageable pageable);
}
