package com.sportbike.marketplace.repository;

import com.sportbike.marketplace.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    Optional<Payment> findByTransactionCode(String transactionCode);
    List<Payment> findByOrder_IdOrderByCreatedAtDesc(UUID orderId);
}
