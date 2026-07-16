package com.sportbike.marketplace.controller;

import com.sportbike.marketplace.dto.OrderDtos;
import com.sportbike.marketplace.security.SecurityUtils;
import com.sportbike.marketplace.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;

    @PostMapping("/orders/{orderId}/payments")
    @PreAuthorize("hasRole('BUYER')")
    public OrderDtos.PaymentResponse create(@PathVariable UUID orderId,
                                            @Valid @RequestBody OrderDtos.CreatePaymentRequest request) {
        return paymentService.create(SecurityUtils.currentUserId(), orderId, request);
    }

    @GetMapping("/orders/{orderId}/payments")
    public List<OrderDtos.PaymentResponse> byOrder(@PathVariable UUID orderId) {
        return paymentService.byOrder(SecurityUtils.currentUserId(), orderId);
    }

    @PostMapping("/payments/mock/{paymentId}/complete")
    @PreAuthorize("hasRole('BUYER')")
    public OrderDtos.PaymentResponse mockComplete(@PathVariable UUID paymentId,
                                                  @RequestParam(defaultValue = "true") boolean success) {
        return paymentService.completeMock(SecurityUtils.currentUserId(), paymentId, success);
    }
}
