package com.sportbike.marketplace.entity;

import com.sportbike.marketplace.enums.ReportStatus;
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
import org.hibernate.annotations.Check;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "violation_reports")
@Check(constraints = "(target_listing_id is not null and target_user_id is null) or (target_listing_id is null and target_user_id is not null)")
public class ViolationReport extends BaseUuidEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reporter_user_id", nullable = false)
    private User reporter;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_listing_id")
    private BicycleListing targetListing;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_user_id")
    private User targetUser;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "handled_by_admin_id")
    private User handledByAdmin;
    @Column(nullable = false)
    private String reason;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;
    private String evidenceUrl;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReportStatus status = ReportStatus.PENDING;
    @Column(columnDefinition = "TEXT")
    private String adminResponse;
    private LocalDateTime resolvedAt;
}
