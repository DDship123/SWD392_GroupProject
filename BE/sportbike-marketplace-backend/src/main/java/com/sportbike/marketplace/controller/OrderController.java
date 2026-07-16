package com.sportbike.marketplace.controller;

import com.sportbike.marketplace.dto.CommonDtos;
import com.sportbike.marketplace.dto.OrderDtos;
import com.sportbike.marketplace.security.SecurityUtils;
import com.sportbike.marketplace.service.OrderService;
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
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<OrderDtos.OrderResponse> create(
            @Valid @RequestBody OrderDtos.CreateOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.create(SecurityUtils.currentUserId(), request));
    }

    @GetMapping
    public CommonDtos.PageResponse<OrderDtos.OrderResponse> mine(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return orderService.mine(SecurityUtils.currentUserId(), page, Math.min(size, 50));
    }

    @GetMapping("/{id}")
    public OrderDtos.OrderResponse get(@PathVariable UUID id) {
        return orderService.getMine(SecurityUtils.currentUserId(), id);
    }

    @PostMapping("/{id}/seller-decision")
    @PreAuthorize("hasRole('SELLER')")
    public OrderDtos.OrderResponse sellerDecision(@PathVariable UUID id,
                                                  @RequestBody OrderDtos.SellerDecisionRequest request) {
        return orderService.sellerDecision(SecurityUtils.currentUserId(), id, request);
    }

    @PostMapping("/{id}/processing")
    @PreAuthorize("hasRole('SELLER')")
    public OrderDtos.OrderResponse processing(@PathVariable UUID id) {
        return orderService.markProcessing(SecurityUtils.currentUserId(), id);
    }

    @PostMapping("/{id}/delivered")
    @PreAuthorize("hasRole('SELLER')")
    public OrderDtos.OrderResponse delivered(@PathVariable UUID id) {
        return orderService.markDelivered(SecurityUtils.currentUserId(), id);
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasRole('BUYER')")
    public OrderDtos.OrderResponse complete(@PathVariable UUID id) {
        return orderService.complete(SecurityUtils.currentUserId(), id);
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('BUYER')")
    public OrderDtos.OrderResponse cancel(@PathVariable UUID id) {
        return orderService.cancel(SecurityUtils.currentUserId(), id);
    }
}
