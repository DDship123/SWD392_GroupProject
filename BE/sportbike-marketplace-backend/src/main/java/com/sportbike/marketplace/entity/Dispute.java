package com.sportbike.marketplace.entity;

import com.sportbike.marketplace.enums.DisputeStatus;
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
@Table(name = "disputes")
public class Dispute extends BaseUuidEntity {
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "opened_by_user_id", nullable = false)
    private User openedBy;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resolved_by_admin_id")
    private User resolvedByAdmin;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supported_by_inspector_id")
    private User supportedByInspector;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inspection_report_id")
    private InspectionReport inspectionReport;
    @Column(nullable = false)
    private String reason;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DisputeStatus status = DisputeStatus.OPEN;
    @Column(columnDefinition = "TEXT")
    private String resolution;
    @Column(precision = 15, scale = 2)
    private BigDecimal refundAmount;
    @Column(nullable = false)
    private LocalDateTime openedAt;
    private LocalDateTime resolvedAt;
}
