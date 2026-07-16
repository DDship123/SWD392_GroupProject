package com.sportbike.marketplace.dto;

import com.sportbike.marketplace.enums.BicycleCondition;
import com.sportbike.marketplace.enums.ListingStatus;
import com.sportbike.marketplace.enums.MediaType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public final class ListingDtos {
    private ListingDtos() {
    }

    public record BicycleRequest(
            @NotNull Long brandId,
            @NotBlank String modelName,
            @Positive Integer manufactureYear,
            @NotBlank String frameSize,
            @NotBlank String frameMaterial,
            @NotBlank String wheelSize,
            @NotBlank String color,
            String groupset,
            @NotBlank String brakeType,
            @DecimalMin("0") Double mileage,
            @NotNull BicycleCondition condition,
            String usageHistory,
            String repairHistory
    ) {
    }

    public record MediaRequest(
            @NotBlank String mediaUrl,
            @NotNull MediaType mediaType,
            int displayOrder,
            boolean thumbnail
    ) {
    }

    public record ListingRequest(
            @NotBlank @Size(max = 180) String title,
            @NotBlank String description,
            @NotNull @DecimalMin("1") BigDecimal price,
            boolean negotiable,
            @NotBlank String location,
            @NotNull Long categoryId,
            @NotNull @Valid BicycleRequest bicycle,
            @NotEmpty List<@Valid MediaRequest> media
    ) {
    }

    public record ModerationRequest(boolean approved, String rejectionReason) {
    }

    public record MediaResponse(UUID id, String mediaUrl, MediaType mediaType,
                                int displayOrder, boolean thumbnail) {
    }

    public record BicycleResponse(UUID id, Long brandId, String brandName, String modelName,
                                  Integer manufactureYear, String frameSize, String frameMaterial,
                                  String wheelSize, String color, String groupset, String brakeType,
                                  Double mileage, BicycleCondition condition, String usageHistory,
                                  String repairHistory) {
    }

    public record ListingResponse(UUID id, UUID sellerId, String sellerName, String title,
                                  String description, BigDecimal price, boolean negotiable,
                                  String location, ListingStatus status, String rejectionReason,
                                  long viewCount, Long categoryId, String categoryName,
                                  BicycleResponse bicycle, List<MediaResponse> media,
                                  boolean inspected, LocalDateTime publishedAt,
                                  LocalDateTime createdAt, LocalDateTime updatedAt) {
    }
}
