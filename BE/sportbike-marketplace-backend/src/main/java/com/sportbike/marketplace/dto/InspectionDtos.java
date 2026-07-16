package com.sportbike.marketplace.dto;

import com.sportbike.marketplace.enums.InspectionResult;
import com.sportbike.marketplace.enums.InspectionStatus;
import com.sportbike.marketplace.enums.MediaType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public final class InspectionDtos {
    private InspectionDtos() {
    }

    public record CreateInspectionRequest(@NotNull UUID listingId,
                                          @NotBlank String inspectionLocation,
                                          String customerNote,
                                          LocalDateTime preferredDate) {
    }

    public record ScheduleRequest(@NotNull LocalDateTime scheduledDate) {
    }

    public record DetailRequest(@NotBlank String componentName,
                                @DecimalMin("0") @DecimalMax("10") double score,
                                @NotBlank String conditionDescription,
                                boolean issueFound,
                                String recommendation) {
    }

    public record MediaRequest(@NotBlank String mediaUrl,
                               @NotNull MediaType mediaType,
                               String description) {
    }

    public record SubmitReportRequest(@DecimalMin("0") @DecimalMax("10") double overallScore,
                                      @NotNull InspectionResult result,
                                      @NotBlank String summary,
                                      String recommendation,
                                      String reportFileUrl,
                                      @NotEmpty List<@Valid DetailRequest> details,
                                      List<@Valid MediaRequest> media) {
    }

    public record InspectionResponse(UUID id, UUID requesterId, UUID listingId,
                                     String listingTitle, UUID inspectorId,
                                     LocalDateTime requestedDate, LocalDateTime scheduledDate,
                                     String inspectionLocation, String customerNote,
                                     BigDecimal estimatedFee, InspectionStatus status,
                                     ReportResponse report) {
    }

    public record ReportResponse(UUID id, String reportCode, double overallScore,
                                 InspectionResult result, String summary,
                                 String recommendation, String reportFileUrl,
                                 LocalDateTime inspectedAt, List<DetailResponse> details,
                                 List<MediaResponse> media) {
    }

    public record DetailResponse(UUID id, String componentName, double score,
                                 String conditionDescription, boolean issueFound,
                                 String recommendation) {
    }

    public record MediaResponse(UUID id, String mediaUrl, MediaType mediaType,
                                String description) {
    }
}
