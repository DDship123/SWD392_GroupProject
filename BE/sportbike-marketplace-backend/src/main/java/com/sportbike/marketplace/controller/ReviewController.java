package com.sportbike.marketplace.controller;

import com.sportbike.marketplace.dto.CommonDtos;
import com.sportbike.marketplace.dto.TrustDtos;
import com.sportbike.marketplace.security.SecurityUtils;
import com.sportbike.marketplace.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;

    @PostMapping
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<TrustDtos.ReviewResponse> create(
            @Valid @RequestBody TrustDtos.CreateReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.create(SecurityUtils.currentUserId(), request));
    }

    @GetMapping("/seller/{sellerId}")
    public CommonDtos.PageResponse<TrustDtos.ReviewResponse> bySeller(
            @PathVariable UUID sellerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return reviewService.bySeller(sellerId, page, Math.min(size, 50));
    }
}
