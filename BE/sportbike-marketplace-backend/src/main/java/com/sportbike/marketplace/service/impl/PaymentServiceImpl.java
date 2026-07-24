package com.sportbike.marketplace.service.impl;

import com.sportbike.marketplace.service.NotificationService;
import com.sportbike.marketplace.service.OrderService;
import com.sportbike.marketplace.service.PaymentService;


import com.sportbike.marketplace.dto.OrderDtos;
import com.sportbike.marketplace.entity.Order;
import com.sportbike.marketplace.entity.Payment;
import com.sportbike.marketplace.enums.ListingStatus;
import com.sportbike.marketplace.enums.NotificationType;
import com.sportbike.marketplace.enums.OrderStatus;
import com.sportbike.marketplace.enums.PaymentStatus;
import com.sportbike.marketplace.enums.PaymentType;
import com.sportbike.marketplace.exception.BusinessException;
import com.sportbike.marketplace.exception.ResourceNotFoundException;
import com.sportbike.marketplace.mapper.OrderMapper;
import com.sportbike.marketplace.repository.BicycleListingRepository;
import com.sportbike.marketplace.repository.OrderRepository;
import com.sportbike.marketplace.repository.PaymentRepository;
import com.sportbike.marketplace.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final BicycleListingRepository listingRepository;
    private final OrderService orderService;
    private final OrderMapper orderMapper;
    private final NotificationService notificationService;

    @Transactional
    public OrderDtos.PaymentResponse create(UUID userId, UUID orderId,
                                            OrderDtos.CreatePaymentRequest request) {
        Order order = orderService.requireOrder(orderId);
        if (!order.getBuyer().getId().equals(userId)) {
            throw new BusinessException("Chỉ Buyer được khởi tạo thanh toán", HttpStatus.FORBIDDEN);
        }
        BigDecimal amount = switch (request.paymentType()) {
            case DEPOSIT -> order.getDepositAmount();
            case FULL_PAYMENT -> order.getAgreedPrice().subtract(order.getDepositAmount());
            case SERVICE_FEE -> order.getServiceFeeAmount();
            case REFUND -> throw new BusinessException("Hoàn tiền chỉ do hệ thống hoặc Admin khởi tạo");
        };
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Số tiền thanh toán phải lớn hơn 0");
        }
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setTransactionCode(CodeGenerator.transactionCode());
        payment.setAmount(amount);
        payment.setPaymentType(request.paymentType());
        payment.setPaymentMethod(request.paymentMethod());
        payment.setStatus(PaymentStatus.PENDING);
        payment = paymentRepository.save(payment);
        if (request.paymentType() == PaymentType.DEPOSIT) {
            order.setStatus(OrderStatus.DEPOSIT_PENDING);
            orderRepository.save(order);
        }
        return orderMapper.toResponse(payment);
    }

    @Transactional
    public OrderDtos.PaymentResponse completeMock(UUID buyerId, UUID paymentId, boolean success) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy giao dịch"));
        if (!payment.getOrder().getBuyer().getId().equals(buyerId)) {
            throw new BusinessException("Bạn không sở hữu giao dịch này", HttpStatus.FORBIDDEN);
        }
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new BusinessException("Giao dịch đã được xử lý");
        }
        payment.setGatewayResponse(success ? "MOCK_SUCCESS" : "MOCK_FAILED");
        if (!success) {
            payment.setStatus(PaymentStatus.FAILED);
            return orderMapper.toResponse(paymentRepository.save(payment));
        }
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setPaidAt(LocalDateTime.now());
        Order order = payment.getOrder();
        if (payment.getPaymentType() == PaymentType.DEPOSIT) {
            order.setStatus(OrderStatus.DEPOSIT_PAID);
            order.getListing().setStatus(ListingStatus.RESERVED);
            listingRepository.save(order.getListing());
        }
        orderRepository.save(order);
        notificationService.send(order.getSeller(), "Buyer đã thanh toán",
                payment.getPaymentType() + " - " + payment.getAmount(),
                NotificationType.PAYMENT, payment.getId());
        notificationService.send(order.getBuyer(), "Thanh toán thành công",
                payment.getTransactionCode(), NotificationType.PAYMENT, payment.getId());
        return orderMapper.toResponse(paymentRepository.save(payment));
    }

    @Transactional(readOnly = true)
    public List<OrderDtos.PaymentResponse> byOrder(UUID userId, UUID orderId) {
        Order order = orderService.requireOrder(orderId);
        if (!order.getBuyer().getId().equals(userId) && !order.getSeller().getId().equals(userId)) {
            throw new BusinessException("Bạn không thuộc đơn hàng này", HttpStatus.FORBIDDEN);
        }
        return paymentRepository.findByOrder_IdOrderByCreatedAtDesc(orderId).stream()
                .map(orderMapper::toResponse).toList();
    }

    @Transactional
    public Payment refund(Order order, BigDecimal amount, String reason) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Số tiền hoàn phải lớn hơn 0");
        }
        Payment refund = new Payment();
        refund.setOrder(order);
        refund.setTransactionCode(CodeGenerator.transactionCode());
        refund.setAmount(amount.negate());
        refund.setPaymentType(PaymentType.REFUND);
        refund.setPaymentMethod("SYSTEM_REFUND");
        refund.setStatus(PaymentStatus.REFUNDED);
        refund.setGatewayResponse(reason);
        refund.setPaidAt(LocalDateTime.now());
        order.setStatus(OrderStatus.REFUNDED);
        orderRepository.save(order);
        return paymentRepository.save(refund);
    }
}
