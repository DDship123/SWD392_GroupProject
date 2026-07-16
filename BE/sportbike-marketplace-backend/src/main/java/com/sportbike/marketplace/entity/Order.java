package com.sportbike.marketplace.entity;

import com.sportbike.marketplace.enums.DeliveryMethod;
import com.sportbike.marketplace.enums.OrderStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "orders")
public class Order extends BaseUuidEntity {
    @Column(nullable = false, unique = true, length = 40)
    private String orderCode;
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "listing_id", nullable = false, unique = true)
    private BicycleListing listing;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "buyer_id", nullable = false)
    private User buyer;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_fee_id")
    private ServiceFee serviceFee;
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal agreedPrice;
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal depositAmount;
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal serviceFeeAmount;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.PENDING;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryMethod deliveryMethod;
    private String deliveryAddress;
    private String buyerNote;
    private String sellerNote;
    private LocalDateTime completedAt;
}
