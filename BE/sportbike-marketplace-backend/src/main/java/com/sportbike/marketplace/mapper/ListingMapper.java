package com.sportbike.marketplace.mapper;

import com.sportbike.marketplace.dto.ListingDtos;
import com.sportbike.marketplace.entity.Bicycle;
import com.sportbike.marketplace.entity.BicycleListing;
import com.sportbike.marketplace.entity.ListingMedia;
import com.sportbike.marketplace.enums.InspectionStatus;
import com.sportbike.marketplace.repository.InspectionRequestRepository;
import com.sportbike.marketplace.repository.ListingMediaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ListingMapper {
    private final ListingMediaRepository mediaRepository;
    private final InspectionRequestRepository inspectionRequestRepository;

    public ListingDtos.ListingResponse toResponse(BicycleListing listing) {
        Bicycle b = listing.getBicycle();
        ListingDtos.BicycleResponse bicycle = new ListingDtos.BicycleResponse(b.getId(),
                b.getBrand().getId(), b.getBrand().getName(), b.getModelName(), b.getManufactureYear(),
                b.getFrameSize(), b.getFrameMaterial(), b.getWheelSize(), b.getColor(), b.getGroupset(),
                b.getBrakeType(), b.getMileage(), b.getCondition(), b.getUsageHistory(), b.getRepairHistory());
        List<ListingDtos.MediaResponse> media = mediaRepository
                .findByListing_IdOrderByDisplayOrderAsc(listing.getId()).stream().map(this::media).toList();
        boolean inspected = inspectionRequestRepository
                .existsByListing_IdAndStatus(listing.getId(), InspectionStatus.COMPLETED);
        return new ListingDtos.ListingResponse(listing.getId(), listing.getSeller().getId(),
                listing.getSeller().getFullName(), listing.getTitle(), listing.getDescription(),
                listing.getPrice(), listing.isNegotiable(), listing.getLocation(), listing.getStatus(),
                listing.getRejectionReason(), listing.getViewCount(), listing.getCategory().getId(),
                listing.getCategory().getName(), bicycle, media, inspected, listing.getPublishedAt(),
                listing.getCreatedAt(), listing.getUpdatedAt());
    }

    private ListingDtos.MediaResponse media(ListingMedia item) {
        return new ListingDtos.MediaResponse(item.getId(), item.getMediaUrl(), item.getMediaType(),
                item.getDisplayOrder(), item.isThumbnail());
    }
}
