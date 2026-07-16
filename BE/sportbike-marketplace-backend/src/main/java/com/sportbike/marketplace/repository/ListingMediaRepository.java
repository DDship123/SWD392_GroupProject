package com.sportbike.marketplace.repository;

import com.sportbike.marketplace.entity.ListingMedia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ListingMediaRepository extends JpaRepository<ListingMedia, UUID> {
    List<ListingMedia> findByListing_IdOrderByDisplayOrderAsc(UUID listingId);
    void deleteByListing_Id(UUID listingId);
}
