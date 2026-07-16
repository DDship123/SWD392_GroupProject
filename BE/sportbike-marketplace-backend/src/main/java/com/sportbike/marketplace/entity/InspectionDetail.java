package com.sportbike.marketplace.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "inspection_details")
public class InspectionDetail extends BaseUuidEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_id", nullable = false)
    private InspectionReport report;
    @Column(nullable = false)
    private String componentName;
    @Column(nullable = false)
    private double score;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String conditionDescription;
    @Column(nullable = false)
    private boolean issueFound;
    @Column(columnDefinition = "TEXT")
    private String recommendation;
}
