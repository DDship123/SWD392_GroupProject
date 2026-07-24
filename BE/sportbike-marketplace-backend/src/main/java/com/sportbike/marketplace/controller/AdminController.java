package com.sportbike.marketplace.controller;

import com.sportbike.marketplace.dto.CommonDtos;
import com.sportbike.marketplace.dto.ListingDtos;
import com.sportbike.marketplace.dto.TrustDtos;
import com.sportbike.marketplace.entity.Brand;
import com.sportbike.marketplace.entity.Category;
import com.sportbike.marketplace.enums.ListingStatus;
import com.sportbike.marketplace.enums.OrderStatus;
import com.sportbike.marketplace.repository.BicycleListingRepository;
import com.sportbike.marketplace.repository.OrderRepository;
import com.sportbike.marketplace.repository.UserRepository;
import com.sportbike.marketplace.security.SecurityUtils;
import com.sportbike.marketplace.service.DisputeService;
import com.sportbike.marketplace.service.ListingService;
import com.sportbike.marketplace.service.LookupService;
import com.sportbike.marketplace.service.ViolationReportService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final ListingService listingService;
    private final ViolationReportService violationReportService;
    private final DisputeService disputeService;
    private final LookupService lookupService;
    private final UserRepository userRepository;
    private final BicycleListingRepository listingRepository;
    private final OrderRepository orderRepository;

    @GetMapping("/listings/pending")
    public CommonDtos.PageResponse<ListingDtos.ListingResponse> pendingListings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return listingService.pending(page, Math.min(size, 50));
    }

    @PostMapping("/listings/{id}/moderate")
    public ListingDtos.ListingResponse moderate(@PathVariable UUID id,
                                                @RequestBody ListingDtos.ModerationRequest request) {
        return listingService.moderate(SecurityUtils.currentUserId(), id, request);
    }

    @GetMapping("/violation-reports/pending")
    public CommonDtos.PageResponse<TrustDtos.ViolationReportResponse> pendingReports(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return violationReportService.pending(page, Math.min(size, 50));
    }

    @PostMapping("/violation-reports/{id}/resolve")
    public TrustDtos.ViolationReportResponse resolveReport(
            @PathVariable UUID id,
            @RequestBody TrustDtos.ResolveViolationReportRequest request) {
        return violationReportService.resolve(SecurityUtils.currentUserId(), id, request);
    }

    @PostMapping("/disputes/{id}/review")
    public TrustDtos.DisputeResponse reviewDispute(@PathVariable UUID id) {
        return disputeService.review(SecurityUtils.currentUserId(), id);
    }

    @PostMapping("/disputes/{id}/resolve")
    public TrustDtos.DisputeResponse resolveDispute(
            @PathVariable UUID id,
            @Valid @RequestBody TrustDtos.ResolveDisputeRequest request) {
        return disputeService.resolve(SecurityUtils.currentUserId(), id, request);
    }

    @PostMapping("/brands")
    public Brand createBrand(@Valid @RequestBody BrandRequest request) {
        return lookupService.createBrand(request.name(), request.country(), null);
    }

    @PostMapping("/categories")
    public Category createCategory(@Valid @RequestBody CategoryRequest request) {
        return lookupService.createCategory(request.name(), request.description());
    }

    @GetMapping("/dashboard")
    public Map<String, Long> dashboard() {
        return Map.of(
                "users", userRepository.count(),
                "activeListings", listingRepository.countByStatus(ListingStatus.ACTIVE),
                "pendingListings", listingRepository.countByStatus(ListingStatus.PENDING_APPROVAL),
                "completedOrders", orderRepository.countByStatus(OrderStatus.COMPLETED),
                "disputedOrders", orderRepository.countByStatus(OrderStatus.DISPUTED));
    }

    public record BrandRequest(@NotBlank String name, String country) {
    }

    public record CategoryRequest(@NotBlank String name, String description) {
    }
}
