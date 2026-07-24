package com.sportbike.marketplace.service;

import com.sportbike.marketplace.dto.ListingDtos;
import com.sportbike.marketplace.entity.BicycleListing;
import com.sportbike.marketplace.entity.User;
import com.sportbike.marketplace.entity.Wishlist;
import com.sportbike.marketplace.entity.WishlistItem;
import com.sportbike.marketplace.entity.id.WishlistItemId;
import com.sportbike.marketplace.enums.ListingStatus;
import com.sportbike.marketplace.exception.BusinessException;
import com.sportbike.marketplace.exception.ResourceNotFoundException;
import com.sportbike.marketplace.mapper.ListingMapper;
import com.sportbike.marketplace.repository.BicycleListingRepository;
import com.sportbike.marketplace.repository.UserRepository;
import com.sportbike.marketplace.repository.WishlistItemRepository;
import com.sportbike.marketplace.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface WishlistService {
    void add(UUID buyerId, UUID listingId);
    void remove(UUID buyerId, UUID listingId);
    List<ListingDtos.ListingResponse> getMine(UUID buyerId);
}
