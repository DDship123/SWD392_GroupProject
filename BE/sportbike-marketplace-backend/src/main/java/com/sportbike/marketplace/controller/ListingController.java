package com.sportbike.marketplace.controller;

import com.sportbike.marketplace.dto.CommonDtos;
import com.sportbike.marketplace.dto.ListingDtos;
import com.sportbike.marketplace.enums.BicycleCondition;
import com.sportbike.marketplace.security.SecurityUtils;
import com.sportbike.marketplace.service.ListingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/listings")
@RequiredArgsConstructor
public class ListingController {
    private final ListingService listingService;

    @GetMapping
    public CommonDtos.PageResponse<ListingDtos.ListingResponse> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String frameSize,
            @RequestParam(required = false) BicycleCondition condition,
            @RequestParam(required = false) Boolean inspectedOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return listingService.search(keyword, brandId, categoryId, minPrice, maxPrice,
                frameSize, condition, inspectedOnly, page, Math.min(size, 50));
    }

    @GetMapping("/{id}")
    public ListingDtos.ListingResponse get(@PathVariable UUID id) {
        return listingService.getPublic(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ListingDtos.ListingResponse> create(
            @Valid @RequestBody ListingDtos.ListingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(listingService.create(SecurityUtils.currentUserId(), request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SELLER')")
    public ListingDtos.ListingResponse update(@PathVariable UUID id,
                                              @Valid @RequestBody ListingDtos.ListingRequest request) {
        return listingService.update(SecurityUtils.currentUserId(), id, request);
    }

    @PostMapping("/{id}/hide")
    @PreAuthorize("hasRole('SELLER')")
    public ListingDtos.ListingResponse hide(@PathVariable UUID id) {
        return listingService.hide(SecurityUtils.currentUserId(), id);
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('SELLER')")
    public CommonDtos.PageResponse<ListingDtos.ListingResponse> mine(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return listingService.sellerListings(SecurityUtils.currentUserId(), page, Math.min(size, 50));
    }
}
