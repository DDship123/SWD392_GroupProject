package com.sportbike.marketplace.service;

import com.sportbike.marketplace.dto.CommonDtos;
import com.sportbike.marketplace.dto.ListingDtos;
import com.sportbike.marketplace.entity.Bicycle;
import com.sportbike.marketplace.entity.BicycleListing;
import com.sportbike.marketplace.entity.Brand;
import com.sportbike.marketplace.entity.Category;
import com.sportbike.marketplace.entity.InspectionRequest;
import com.sportbike.marketplace.entity.ListingMedia;
import com.sportbike.marketplace.entity.User;
import com.sportbike.marketplace.enums.BicycleCondition;
import com.sportbike.marketplace.enums.InspectionStatus;
import com.sportbike.marketplace.enums.ListingStatus;
import com.sportbike.marketplace.enums.NotificationType;
import com.sportbike.marketplace.enums.UserRole;
import com.sportbike.marketplace.exception.BusinessException;
import com.sportbike.marketplace.exception.ResourceNotFoundException;
import com.sportbike.marketplace.mapper.ListingMapper;
import com.sportbike.marketplace.repository.BicycleListingRepository;
import com.sportbike.marketplace.repository.BicycleRepository;
import com.sportbike.marketplace.repository.BrandRepository;
import com.sportbike.marketplace.repository.CategoryRepository;
import com.sportbike.marketplace.repository.ListingMediaRepository;
import com.sportbike.marketplace.repository.UserRepository;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Subquery;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public interface ListingService {
    CommonDtos.PageResponse<ListingDtos.ListingResponse> search(String keyword, Long brandId, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice,
            String frameSize, BicycleCondition condition, Boolean inspectedOnly, int page, int size);
    ListingDtos.ListingResponse getPublic(UUID id);
    ListingDtos.ListingResponse create(UUID sellerId, ListingDtos.ListingRequest request);
    ListingDtos.ListingResponse update(UUID sellerId, UUID listingId,
                                               ListingDtos.ListingRequest request);
    ListingDtos.ListingResponse hide(UUID sellerId, UUID listingId);
    ListingDtos.ListingResponse moderate(UUID adminId, UUID listingId,
                                                 ListingDtos.ModerationRequest request);
    CommonDtos.PageResponse<ListingDtos.ListingResponse> sellerListings(UUID sellerId, int page, int size);
    CommonDtos.PageResponse<ListingDtos.ListingResponse> pending(int page, int size);
}
