package com.sportbike.marketplace.repository;

import com.sportbike.marketplace.entity.BicycleListing;
import com.sportbike.marketplace.enums.ListingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

public interface BicycleListingRepository extends JpaRepository<BicycleListing, UUID>, JpaSpecificationExecutor<BicycleListing> {
    Page<BicycleListing> findBySeller_Id(UUID sellerId, Pageable pageable);
    Page<BicycleListing> findByStatus(ListingStatus status, Pageable pageable);
    List<BicycleListing> findTop10ByStatusOrderByCreatedAtDesc(ListingStatus status);
    long countByStatus(ListingStatus status);
    boolean existsByTitleIgnoreCase(String title);
}
