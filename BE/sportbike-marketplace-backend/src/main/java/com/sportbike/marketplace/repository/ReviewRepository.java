package com.sportbike.marketplace.repository;

import com.sportbike.marketplace.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface ReviewRepository extends JpaRepository<Review, UUID> {
    Optional<Review> findByOrder_Id(UUID orderId);
    Page<Review> findByReviewedSeller_IdAndHiddenFalse(UUID sellerId, Pageable pageable);
}
