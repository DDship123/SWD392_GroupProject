package com.sportbike.marketplace.entity;

import com.sportbike.marketplace.enums.InspectionResult;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "inspection_reports")
public class InspectionReport extends BaseUuidEntity {
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false, unique = true)
    private InspectionRequest request;
    @Column(nullable = false, unique = true, length = 40)
    private String reportCode;
    @Column(nullable = false)
    private double overallScore;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InspectionResult result;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String summary;
    @Column(columnDefinition = "TEXT")
    private String recommendation;
    private String reportFileUrl;
    @Column(nullable = false)
    private LocalDateTime inspectedAt;
}
