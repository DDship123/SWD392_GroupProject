package com.sportbike.marketplace.mapper;

import com.sportbike.marketplace.dto.TrustDtos;
import com.sportbike.marketplace.entity.Dispute;
import com.sportbike.marketplace.entity.DisputeEvidence;
import com.sportbike.marketplace.entity.Review;
import com.sportbike.marketplace.entity.ViolationReport;
import com.sportbike.marketplace.repository.DisputeEvidenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TrustMapper {
    private final DisputeEvidenceRepository evidenceRepository;

    public TrustDtos.ReviewResponse review(Review review) {
        return new TrustDtos.ReviewResponse(review.getId(), review.getOrder().getId(),
                review.getReviewerBuyer().getId(), review.getReviewerBuyer().getFullName(),
                review.getReviewedSeller().getId(), review.getRating(), review.getComment(),
                review.getCreatedAt());
    }

    public TrustDtos.ViolationReportResponse report(ViolationReport report) {
        return new TrustDtos.ViolationReportResponse(report.getId(), report.getReporter().getId(),
                report.getTargetListing() == null ? null : report.getTargetListing().getId(),
                report.getTargetUser() == null ? null : report.getTargetUser().getId(),
                report.getReason(), report.getDescription(), report.getEvidenceUrl(), report.getStatus(),
                report.getAdminResponse(), report.getCreatedAt(), report.getResolvedAt());
    }

    public TrustDtos.DisputeResponse dispute(Dispute dispute) {
        var evidence = evidenceRepository.findByDispute_IdOrderBySubmittedAtAsc(dispute.getId())
                .stream().map(this::evidence).toList();
        return new TrustDtos.DisputeResponse(dispute.getId(), dispute.getOrder().getId(),
                dispute.getOpenedBy().getId(),
                dispute.getResolvedByAdmin() == null ? null : dispute.getResolvedByAdmin().getId(),
                dispute.getSupportedByInspector() == null ? null : dispute.getSupportedByInspector().getId(),
                dispute.getInspectionReport() == null ? null : dispute.getInspectionReport().getId(),
                dispute.getReason(), dispute.getDescription(), dispute.getStatus(), dispute.getResolution(),
                dispute.getRefundAmount(), dispute.getOpenedAt(), dispute.getResolvedAt(), evidence);
    }

    private TrustDtos.EvidenceResponse evidence(DisputeEvidence evidence) {
        return new TrustDtos.EvidenceResponse(evidence.getId(), evidence.getSubmittedBy().getId(),
                evidence.getEvidenceType(), evidence.getDescription(), evidence.getFileUrl(),
                evidence.getSubmittedAt());
    }
}
