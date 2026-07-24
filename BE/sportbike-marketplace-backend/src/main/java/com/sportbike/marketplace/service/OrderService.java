package com.sportbike.marketplace.service;

import com.sportbike.marketplace.dto.CommonDtos;
import com.sportbike.marketplace.dto.OrderDtos;
import com.sportbike.marketplace.entity.BicycleListing;
import com.sportbike.marketplace.entity.Order;
import com.sportbike.marketplace.entity.ServiceFee;
import com.sportbike.marketplace.entity.User;
import com.sportbike.marketplace.enums.ListingStatus;
import com.sportbike.marketplace.enums.NotificationType;
import com.sportbike.marketplace.enums.OrderStatus;
import com.sportbike.marketplace.enums.UserRole;
import com.sportbike.marketplace.exception.BusinessException;
import com.sportbike.marketplace.exception.ResourceNotFoundException;
import com.sportbike.marketplace.mapper.OrderMapper;
import com.sportbike.marketplace.repository.BicycleListingRepository;
import com.sportbike.marketplace.repository.OrderRepository;
import com.sportbike.marketplace.repository.ServiceFeeRepository;
import com.sportbike.marketplace.repository.UserRepository;
import com.sportbike.marketplace.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

public interface OrderService {
    OrderDtos.OrderResponse create(UUID buyerId, OrderDtos.CreateOrderRequest request);
    CommonDtos.PageResponse<OrderDtos.OrderResponse> mine(UUID userId, int page, int size);
    OrderDtos.OrderResponse getMine(UUID userId, UUID orderId);
    OrderDtos.OrderResponse sellerDecision(UUID sellerId, UUID orderId,
                                                  OrderDtos.SellerDecisionRequest request);
    OrderDtos.OrderResponse markProcessing(UUID sellerId, UUID orderId);
    OrderDtos.OrderResponse markDelivered(UUID sellerId, UUID orderId);
    OrderDtos.OrderResponse complete(UUID buyerId, UUID orderId);
    OrderDtos.OrderResponse cancel(UUID buyerId, UUID orderId);
    Order requireOrder(UUID orderId);
}
