package com.sportbike.marketplace.service.impl;

import com.sportbike.marketplace.service.WishlistService;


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

@Service
@RequiredArgsConstructor
public class WishlistServiceImpl implements WishlistService {
    private final WishlistRepository wishlistRepository;
    private final WishlistItemRepository itemRepository;
    private final BicycleListingRepository listingRepository;
    private final UserRepository userRepository;
    private final ListingMapper listingMapper;

    @Transactional
    public void add(UUID buyerId, UUID listingId) {
        Wishlist wishlist = wishlistRepository.findByBuyer_Id(buyerId).orElseGet(() -> createWishlist(buyerId));
        BicycleListing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tin đăng"));
        if (listing.getStatus() != ListingStatus.ACTIVE) {
            throw new BusinessException("Chỉ có thể lưu tin đăng đang hoạt động");
        }
        WishlistItemId id = new WishlistItemId(wishlist.getId(), listingId);
        if (itemRepository.existsById(id)) {
            return;
        }
        WishlistItem item = new WishlistItem();
        item.setId(id);
        item.setWishlist(wishlist);
        item.setListing(listing);
        item.setAddedAt(LocalDateTime.now());
        itemRepository.save(item);
    }

    @Transactional
    public void remove(UUID buyerId, UUID listingId) {
        Wishlist wishlist = wishlistRepository.findByBuyer_Id(buyerId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh sách yêu thích"));
        itemRepository.deleteById(new WishlistItemId(wishlist.getId(), listingId));
    }

    @Transactional(readOnly = true)
    public List<ListingDtos.ListingResponse> getMine(UUID buyerId) {
        Wishlist wishlist = wishlistRepository.findByBuyer_Id(buyerId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh sách yêu thích"));
        return itemRepository.findByWishlist_IdOrderByAddedAtDesc(wishlist.getId()).stream()
                .map(WishlistItem::getListing).map(listingMapper::toResponse).toList();
    }

    private Wishlist createWishlist(UUID buyerId) {
        User buyer = userRepository.findById(buyerId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));
        Wishlist wishlist = new Wishlist();
        wishlist.setBuyer(buyer);
        return wishlistRepository.save(wishlist);
    }
}
