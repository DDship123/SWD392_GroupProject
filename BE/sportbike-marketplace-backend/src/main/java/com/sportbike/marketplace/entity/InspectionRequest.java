package com.sportbike.marketplace.entity;

import com.sportbike.marketplace.enums.InspectionStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
@Table(name = "inspection_requests")
public class InspectionRequest extends BaseUuidEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requester_user_id", nullable = false)
    private User requester;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "listing_id", nullable = false)
    private BicycleListing listing;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inspector_id")
    private User inspector;
    @Column(nullable = false)
    private LocalDateTime requestedDate;
    private LocalDateTime scheduledDate;
    @Column(nullable = false)
    private String inspectionLocation;
    @Column(columnDefinition = "TEXT")
    private String customerNote;
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal estimatedFee;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InspectionStatus status = InspectionStatus.REQUESTED;
}
