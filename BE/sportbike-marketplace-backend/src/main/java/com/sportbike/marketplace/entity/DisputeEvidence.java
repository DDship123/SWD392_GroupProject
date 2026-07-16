package com.sportbike.marketplace.entity;

import com.sportbike.marketplace.enums.MediaType;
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

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "dispute_evidence")
public class DisputeEvidence extends BaseUuidEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dispute_id", nullable = false)
    private Dispute dispute;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "submitted_by_user_id", nullable = false)
    private User submittedBy;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MediaType evidenceType;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(nullable = false)
    private String fileUrl;
    @Column(nullable = false)
    private LocalDateTime submittedAt;
}
