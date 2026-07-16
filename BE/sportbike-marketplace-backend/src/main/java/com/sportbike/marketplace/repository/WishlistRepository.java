package com.sportbike.marketplace.repository;

import com.sportbike.marketplace.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface WishlistRepository extends JpaRepository<Wishlist, UUID> {
    Optional<Wishlist> findByBuyer_Id(UUID buyerId);
}
