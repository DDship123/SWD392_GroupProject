package com.sportbike.marketplace.controller;

import com.sportbike.marketplace.dto.CommonDtos;
import com.sportbike.marketplace.dto.ListingDtos;
import com.sportbike.marketplace.security.SecurityUtils;
import com.sportbike.marketplace.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
@PreAuthorize("hasRole('BUYER')")
public class WishlistController {
    private final WishlistService wishlistService;

    @GetMapping
    public List<ListingDtos.ListingResponse> mine() {
        return wishlistService.getMine(SecurityUtils.currentUserId());
    }

    @PostMapping("/{listingId}")
    public CommonDtos.ApiMessage add(@PathVariable UUID listingId) {
        wishlistService.add(SecurityUtils.currentUserId(), listingId);
        return new CommonDtos.ApiMessage("Đã thêm vào danh sách yêu thích");
    }

    @DeleteMapping("/{listingId}")
    public CommonDtos.ApiMessage remove(@PathVariable UUID listingId) {
        wishlistService.remove(SecurityUtils.currentUserId(), listingId);
        return new CommonDtos.ApiMessage("Đã xóa khỏi danh sách yêu thích");
    }
}
