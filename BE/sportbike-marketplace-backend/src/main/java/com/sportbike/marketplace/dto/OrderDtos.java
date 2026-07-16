package com.sportbike.marketplace.dto;

import com.sportbike.marketplace.enums.DeliveryMethod;
import com.sportbike.marketplace.enums.OrderStatus;
import com.sportbike.marketplace.enums.PaymentStatus;
import com.sportbike.marketplace.enums.PaymentType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public final class OrderDtos {
    private OrderDtos() {
    }

    public record CreateOrderRequest(
            @NotNull UUID listingId,
            @NotNull @DecimalMin("0") BigDecimal depositAmount,
            @NotNull DeliveryMethod deliveryMethod,
            String deliveryAddress,
            String buyerNote
    ) {
    }

    public record SellerDecisionRequest(boolean accepted, String sellerNote) {
    }

    public record OrderResponse(UUID id, String orderCode, UUID listingId, String listingTitle,
                                UUID buyerId, UUID sellerId, BigDecimal agreedPrice,
                                BigDecimal depositAmount, BigDecimal serviceFeeAmount,
                                OrderStatus status, DeliveryMethod deliveryMethod,
                                String deliveryAddress, String buyerNote, String sellerNote,
                                LocalDateTime createdAt, LocalDateTime completedAt) {
    }

    public record CreatePaymentRequest(@NotNull PaymentType paymentType,
                                       @NotBlank String paymentMethod) {
    }

    public record PaymentResponse(UUID id, UUID orderId, String transactionCode,
                                  BigDecimal amount, PaymentType paymentType,
                                  String paymentMethod, PaymentStatus status,
                                  String checkoutUrl, LocalDateTime paidAt,
                                  LocalDateTime createdAt) {
    }
}
