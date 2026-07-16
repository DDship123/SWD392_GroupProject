package com.sportbike.marketplace.repository;

import com.sportbike.marketplace.entity.Order;
import com.sportbike.marketplace.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    Optional<Order> findByOrderCode(String orderCode);
    Optional<Order> findByListing_Id(UUID listingId);
    Page<Order> findByBuyer_IdOrSeller_Id(UUID buyerId, UUID sellerId, Pageable pageable);
    long countByStatus(OrderStatus status);
}
