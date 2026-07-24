package com.sportbike.marketplace.service;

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

public interface PaymentService {
    OrderDtos.PaymentResponse create(UUID userId, UUID orderId,
                                            OrderDtos.CreatePaymentRequest request);
    OrderDtos.PaymentResponse completeMock(UUID buyerId, UUID paymentId, boolean success);
    List<OrderDtos.PaymentResponse> byOrder(UUID userId, UUID orderId);
    Payment refund(Order order, BigDecimal amount, String reason);
}
