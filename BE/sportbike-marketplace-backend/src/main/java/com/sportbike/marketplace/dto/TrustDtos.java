package com.sportbike.marketplace.dto;

import com.sportbike.marketplace.enums.DisputeStatus;
import com.sportbike.marketplace.enums.MediaType;
import com.sportbike.marketplace.enums.ReportStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public final class TrustDtos {
    private TrustDtos() {
    }

    public record CreateReviewRequest(@NotNull UUID orderId,
                                      @Min(1) @Max(5) int rating,
                                      String comment) {
    }

    public record ReviewResponse(UUID id, UUID orderId, UUID reviewerId,
                                 String reviewerName, UUID sellerId, int rating,
                                 String comment, LocalDateTime createdAt) {
    }

    public record CreateViolationReportRequest(UUID targetListingId, UUID targetUserId,
                                               @NotBlank String reason,
                                               @NotBlank String description,
                                               String evidenceUrl) {
    }

    public record ResolveViolationReportRequest(boolean valid, String adminResponse,
                                                boolean hideListing, boolean suspendUser) {
    }

    public record ViolationReportResponse(UUID id, UUID reporterId, UUID targetListingId,
                                          UUID targetUserId, String reason, String description,
                                          String evidenceUrl, ReportStatus status,
                                          String adminResponse, LocalDateTime createdAt,
                                          LocalDateTime resolvedAt) {
    }

    public record OpenDisputeRequest(@NotNull UUID orderId,
                                     @NotBlank String reason,
                                     @NotBlank String description) {
    }

    public record AddEvidenceRequest(@NotNull MediaType evidenceType,
                                     String description,
                                     @NotBlank String fileUrl) {
    }

    public record ResolveDisputeRequest(@NotBlank String resolution,
                                        BigDecimal refundAmount,
                                        boolean closeAfterResolution) {
    }

    public record DisputeResponse(UUID id, UUID orderId, UUID openedById,
                                  UUID resolvedByAdminId, UUID supportedByInspectorId,
                                  UUID inspectionReportId, String reason, String description,
                                  DisputeStatus status, String resolution,
                                  BigDecimal refundAmount, LocalDateTime openedAt,
                                  LocalDateTime resolvedAt, List<EvidenceResponse> evidence) {
    }

    public record EvidenceResponse(UUID id, UUID submittedById, MediaType evidenceType,
                                   String description, String fileUrl,
                                   LocalDateTime submittedAt) {
    }
}
