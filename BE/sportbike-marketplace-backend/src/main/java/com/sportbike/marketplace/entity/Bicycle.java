package com.sportbike.marketplace.entity;

import com.sportbike.marketplace.enums.BicycleCondition;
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

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "bicycles")
public class Bicycle extends BaseUuidEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "brand_id", nullable = false)
    private Brand brand;
    @Column(nullable = false)
    private String modelName;
    private Integer manufactureYear;
    @Column(nullable = false)
    private String frameSize;
    @Column(nullable = false)
    private String frameMaterial;
    @Column(nullable = false)
    private String wheelSize;
    @Column(nullable = false)
    private String color;
    private String groupset;
    @Column(nullable = false)
    private String brakeType;
    private Double mileage;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BicycleCondition condition;
    @Column(columnDefinition = "TEXT")
    private String usageHistory;
    @Column(columnDefinition = "TEXT")
    private String repairHistory;
}
