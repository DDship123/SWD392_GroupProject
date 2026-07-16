package com.sportbike.marketplace.repository;

import com.sportbike.marketplace.entity.WishlistItem;
import com.sportbike.marketplace.entity.id.WishlistItemId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, WishlistItemId> {
    List<WishlistItem> findByWishlist_IdOrderByAddedAtDesc(UUID wishlistId);
}
