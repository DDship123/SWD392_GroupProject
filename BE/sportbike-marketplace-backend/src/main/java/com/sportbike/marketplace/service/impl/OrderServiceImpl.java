package com.sportbike.marketplace.service.impl;

import com.sportbike.marketplace.service.NotificationService;
import com.sportbike.marketplace.service.OrderService;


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

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final BicycleListingRepository listingRepository;
    private final UserRepository userRepository;
    private final ServiceFeeRepository serviceFeeRepository;
    private final OrderMapper orderMapper;
    private final NotificationService notificationService;

    @Transactional
    public OrderDtos.OrderResponse create(UUID buyerId, OrderDtos.CreateOrderRequest request) {
        User buyer = userRepository.findById(buyerId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Buyer"));
        if (buyer.getRole() != UserRole.BUYER) {
            throw new BusinessException("Chỉ Buyer được tạo đơn hàng");
        }
        BicycleListing listing = listingRepository.findById(request.listingId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tin đăng"));
        if (listing.getStatus() != ListingStatus.ACTIVE) {
            throw new BusinessException("Tin đăng không còn khả dụng");
        }
        if (listing.getSeller().getId().equals(buyerId)) {
            throw new BusinessException("Không thể mua tin đăng của chính bạn");
        }
        if (orderRepository.findByListing_Id(listing.getId()).isPresent()) {
            throw new BusinessException("Tin đăng đã có đơn hàng", HttpStatus.CONFLICT);
        }
        if (request.depositAmount().compareTo(listing.getPrice()) > 0) {
            throw new BusinessException("Tiền đặt cọc không được lớn hơn giá xe");
        }

        ServiceFee serviceFee = serviceFeeRepository.findFirstByActiveTrueOrderByEffectiveFromDesc().orElse(null);
        Order order = new Order();
        order.setOrderCode(CodeGenerator.orderCode());
        order.setListing(listing);
        order.setBuyer(buyer);
        order.setSeller(listing.getSeller());
        order.setServiceFee(serviceFee);
        order.setAgreedPrice(listing.getPrice());
        order.setDepositAmount(request.depositAmount());
        order.setServiceFeeAmount(calculateFee(listing.getPrice(), serviceFee));
        order.setStatus(OrderStatus.PENDING);
        order.setDeliveryMethod(request.deliveryMethod());
        order.setDeliveryAddress(request.deliveryAddress());
        order.setBuyerNote(request.buyerNote());
        order = orderRepository.save(order);
        notificationService.send(order.getSeller(), "Có đơn mua mới",
                buyer.getFullName() + " muốn mua " + listing.getTitle(),
                NotificationType.ORDER, order.getId());
        return orderMapper.toResponse(order);
    }

    @Transactional(readOnly = true)
    public CommonDtos.PageResponse<OrderDtos.OrderResponse> mine(UUID userId, int page, int size) {
        return CommonDtos.PageResponse.from(orderRepository.findByBuyer_IdOrSeller_Id(userId, userId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))), orderMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public OrderDtos.OrderResponse getMine(UUID userId, UUID orderId) {
        return orderMapper.toResponse(owned(userId, orderId));
    }

    @Transactional
    public OrderDtos.OrderResponse sellerDecision(UUID sellerId, UUID orderId,
                                                  OrderDtos.SellerDecisionRequest request) {
        Order order = owned(sellerId, orderId);
        if (!order.getSeller().getId().equals(sellerId)) {
            throw new BusinessException("Chỉ Seller của đơn hàng được xác nhận", HttpStatus.FORBIDDEN);
        }
        if (order.getStatus() != OrderStatus.DEPOSIT_PAID && order.getStatus() != OrderStatus.PENDING) {
            throw new BusinessException("Trạng thái đơn hàng không cho phép Seller xử lý");
        }
        order.setSellerNote(request.sellerNote());
        if (request.accepted()) {
            order.setStatus(OrderStatus.SELLER_CONFIRMED);
        } else {
            order.setStatus(OrderStatus.REJECTED);
            if (order.getListing().getStatus() == ListingStatus.RESERVED) {
                order.getListing().setStatus(ListingStatus.ACTIVE);
                listingRepository.save(order.getListing());
            }
        }
        order = orderRepository.save(order);
        notificationService.send(order.getBuyer(), request.accepted() ? "Seller đã xác nhận đơn" : "Seller đã từ chối đơn",
                order.getOrderCode(), NotificationType.ORDER, order.getId());
        return orderMapper.toResponse(order);
    }

    @Transactional
    public OrderDtos.OrderResponse markProcessing(UUID sellerId, UUID orderId) {
        Order order = owned(sellerId, orderId);
        requireSeller(order, sellerId);
        if (order.getStatus() != OrderStatus.SELLER_CONFIRMED) {
            throw new BusinessException("Đơn phải được Seller xác nhận trước");
        }
        order.setStatus(OrderStatus.PROCESSING);
        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderDtos.OrderResponse markDelivered(UUID sellerId, UUID orderId) {
        Order order = owned(sellerId, orderId);
        requireSeller(order, sellerId);
        if (order.getStatus() != OrderStatus.PROCESSING) {
            throw new BusinessException("Đơn chưa ở trạng thái đang xử lý");
        }
        order.setStatus(OrderStatus.DELIVERED);
        notificationService.send(order.getBuyer(), "Xe đã được giao", order.getOrderCode(),
                NotificationType.ORDER, order.getId());
        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderDtos.OrderResponse complete(UUID buyerId, UUID orderId) {
        Order order = owned(buyerId, orderId);
        if (!order.getBuyer().getId().equals(buyerId)) {
            throw new BusinessException("Chỉ Buyer của đơn hàng được xác nhận nhận xe", HttpStatus.FORBIDDEN);
        }
        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new BusinessException("Đơn chưa được giao");
        }
        order.setStatus(OrderStatus.COMPLETED);
        order.setCompletedAt(LocalDateTime.now());
        order.getListing().setStatus(ListingStatus.SOLD);
        listingRepository.save(order.getListing());
        notificationService.send(order.getSeller(), "Đơn hàng đã hoàn tất", order.getOrderCode(),
                NotificationType.ORDER, order.getId());
        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderDtos.OrderResponse cancel(UUID buyerId, UUID orderId) {
        Order order = owned(buyerId, orderId);
        if (!order.getBuyer().getId().equals(buyerId)) {
            throw new BusinessException("Chỉ Buyer của đơn hàng được hủy", HttpStatus.FORBIDDEN);
        }
        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.DEPOSIT_PENDING) {
            throw new BusinessException("Không thể hủy đơn ở trạng thái hiện tại");
        }
        order.setStatus(OrderStatus.CANCELLED);
        return orderMapper.toResponse(orderRepository.save(order));
    }

    public Order requireOrder(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));
    }

    private Order owned(UUID userId, UUID orderId) {
        Order order = requireOrder(orderId);
        if (!order.getBuyer().getId().equals(userId) && !order.getSeller().getId().equals(userId)) {
            throw new BusinessException("Bạn không thuộc đơn hàng này", HttpStatus.FORBIDDEN);
        }
        return order;
    }

    private void requireSeller(Order order, UUID sellerId) {
        if (!order.getSeller().getId().equals(sellerId)) {
            throw new BusinessException("Chỉ Seller của đơn hàng được thực hiện", HttpStatus.FORBIDDEN);
        }
    }

    private BigDecimal calculateFee(BigDecimal price, ServiceFee fee) {
        if (fee == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal result = fee.getFixedAmount() == null ? BigDecimal.ZERO : fee.getFixedAmount();
        if (fee.getPercentage() != null) {
            result = result.add(price.multiply(BigDecimal.valueOf(fee.getPercentage()))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
        }
        return result;
    }
}
