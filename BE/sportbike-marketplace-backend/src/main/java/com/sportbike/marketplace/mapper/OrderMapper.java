package com.sportbike.marketplace.mapper;

import com.sportbike.marketplace.dto.OrderDtos;
import com.sportbike.marketplace.entity.Order;
import com.sportbike.marketplace.entity.Payment;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {
    public OrderDtos.OrderResponse toResponse(Order order) {
        return new OrderDtos.OrderResponse(order.getId(), order.getOrderCode(), order.getListing().getId(),
                order.getListing().getTitle(), order.getBuyer().getId(), order.getSeller().getId(),
                order.getAgreedPrice(), order.getDepositAmount(), order.getServiceFeeAmount(),
                order.getStatus(), order.getDeliveryMethod(), order.getDeliveryAddress(),
                order.getBuyerNote(), order.getSellerNote(), order.getCreatedAt(), order.getCompletedAt());
    }

    public OrderDtos.PaymentResponse toResponse(Payment payment) {
        String checkout = payment.getStatus().name().equals("PENDING")
                ? "/api/payments/mock/" + payment.getId() + "/complete" : null;
        return new OrderDtos.PaymentResponse(payment.getId(), payment.getOrder().getId(),
                payment.getTransactionCode(), payment.getAmount(), payment.getPaymentType(),
                payment.getPaymentMethod(), payment.getStatus(), checkout, payment.getPaidAt(),
                payment.getCreatedAt());
    }
}
