package com.sportbike.marketplace.service.impl;

import com.sportbike.marketplace.service.ListingService;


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
import com.sportbike.marketplace.service.NotificationService;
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

@Service
@RequiredArgsConstructor
public class ListingServiceImpl implements ListingService {
    private final BicycleListingRepository listingRepository;
    private final BicycleRepository bicycleRepository;
    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;
    private final ListingMediaRepository mediaRepository;
    private final UserRepository userRepository;
    private final ListingMapper listingMapper;
    private final NotificationService notificationService;

    @Transactional(readOnly = true)
    public CommonDtos.PageResponse<ListingDtos.ListingResponse> search(
            String keyword, Long brandId, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice,
            String frameSize, BicycleCondition condition, Boolean inspectedOnly, int page, int size) {
        Specification<BicycleListing> spec = (root, query, cb) ->
                cb.equal(root.get("status"), ListingStatus.ACTIVE);
        if (keyword != null && !keyword.isBlank()) {
            String pattern = "%" + keyword.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern),
                    cb.like(cb.lower(root.join("bicycle", JoinType.INNER).get("modelName")), pattern)));
        }
        if (brandId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(
                    root.join("bicycle").join("brand").get("id"), brandId));
        }
        if (categoryId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId));
        }
        if (minPrice != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("price"), minPrice));
        }
        if (maxPrice != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("price"), maxPrice));
        }
        if (frameSize != null && !frameSize.isBlank()) {
            spec = spec.and((root, query, cb) -> cb.equal(
                    cb.lower(root.join("bicycle").get("frameSize")), frameSize.trim().toLowerCase()));
        }
        if (condition != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.join("bicycle").get("condition"), condition));
        }
        if (Boolean.TRUE.equals(inspectedOnly)) {
            spec = spec.and((root, query, cb) -> {
                Subquery<UUID> subquery = query.subquery(UUID.class);
                var inspection = subquery.from(InspectionRequest.class);
                subquery.select(inspection.get("id")).where(
                        cb.equal(inspection.get("listing"), root),
                        cb.equal(inspection.get("status"), InspectionStatus.COMPLETED));
                return cb.exists(subquery);
            });
        }
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "publishedAt"));
        return CommonDtos.PageResponse.from(listingRepository.findAll(spec, pageable), listingMapper::toResponse);
    }

    @Transactional
    public ListingDtos.ListingResponse getPublic(UUID id) {
        BicycleListing listing = get(id);
//        if (listing.getStatus() != ListingStatus.ACTIVE && listing.getStatus() != ListingStatus.RESERVED
//                && listing.getStatus() != ListingStatus.SOLD) {
//            throw new ResourceNotFoundException("Không tìm thấy tin đăng");
//        }
        listing.setViewCount(listing.getViewCount() + 1);
        return listingMapper.toResponse(listingRepository.save(listing));
    }

    @Transactional
    public ListingDtos.ListingResponse create(UUID sellerId, ListingDtos.ListingRequest request) {
        User seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Seller"));
        if (seller.getRole() != UserRole.SELLER) {
            throw new BusinessException("Chỉ Seller được đăng tin bán xe");
        }
        Brand brand = brandRepository.findById(request.bicycle().brandId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thương hiệu"));
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy loại xe"));

        Bicycle bicycle = bicycleRepository.save(toBicycle(request.bicycle(), brand));
        BicycleListing listing = new BicycleListing();
        listing.setSeller(seller);
        listing.setBicycle(bicycle);
        listing.setCategory(category);
        apply(listing, request);
        listing.setStatus(ListingStatus.PENDING_APPROVAL);
        listing = listingRepository.save(listing);
        saveMedia(listing, request);
        for (User admin : userRepository.findByRole(UserRole.ADMIN)) {
            notificationService.send(admin, "Tin đăng mới chờ duyệt",
                    seller.getFullName() + " vừa gửi tin: " + listing.getTitle(),
                    NotificationType.LISTING, listing.getId());
        }
        return listingMapper.toResponse(listing);
    }

    @Transactional
    public ListingDtos.ListingResponse update(UUID sellerId, UUID listingId,
                                               ListingDtos.ListingRequest request) {
        BicycleListing listing = ownedListing(sellerId, listingId);
        if (listing.getStatus() == ListingStatus.SOLD || listing.getStatus() == ListingStatus.RESERVED) {
            throw new BusinessException("Không thể sửa tin đang được giao dịch hoặc đã bán");
        }
        Brand brand = brandRepository.findById(request.bicycle().brandId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thương hiệu"));
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy loại xe"));
        updateBicycle(listing.getBicycle(), request.bicycle(), brand);
        bicycleRepository.save(listing.getBicycle());
        listing.setCategory(category);
        apply(listing, request);
        listing.setStatus(ListingStatus.PENDING_APPROVAL);
        listing.setRejectionReason(null);
        listing = listingRepository.save(listing);
        mediaRepository.deleteByListing_Id(listingId);
        saveMedia(listing, request);
        return listingMapper.toResponse(listing);
    }

    @Transactional
    public ListingDtos.ListingResponse hide(UUID sellerId, UUID listingId) {
        BicycleListing listing = ownedListing(sellerId, listingId);
        if (listing.getStatus() != ListingStatus.ACTIVE) {
            throw new BusinessException("Chỉ có thể ẩn tin đang hoạt động");
        }
        listing.setStatus(ListingStatus.HIDDEN);
        return listingMapper.toResponse(listingRepository.save(listing));
    }

    @Transactional
    public ListingDtos.ListingResponse moderate(UUID adminId, UUID listingId,
                                                 ListingDtos.ModerationRequest request) {
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Admin"));
        BicycleListing listing = get(listingId);
        if (listing.getStatus() != ListingStatus.PENDING_APPROVAL) {
            throw new BusinessException("Tin đăng không ở trạng thái chờ duyệt");
        }
        listing.setModeratedByAdmin(admin);
        listing.setModeratedAt(LocalDateTime.now());
        if (request.approved()) {
            listing.setStatus(ListingStatus.ACTIVE);
            listing.setPublishedAt(LocalDateTime.now());
            listing.setRejectionReason(null);
        } else {
            if (request.rejectionReason() == null || request.rejectionReason().isBlank()) {
                throw new BusinessException("Cần nhập lý do từ chối");
            }
            listing.setStatus(ListingStatus.REJECTED);
            listing.setRejectionReason(request.rejectionReason().trim());
        }
        listing = listingRepository.save(listing);
        notificationService.send(listing.getSeller(), request.approved() ? "Tin đăng đã được duyệt" : "Tin đăng bị từ chối",
                request.approved() ? listing.getTitle() + " đã được công khai" : request.rejectionReason(),
                NotificationType.LISTING, listing.getId());
        return listingMapper.toResponse(listing);
    }

    @Transactional(readOnly = true)
    public CommonDtos.PageResponse<ListingDtos.ListingResponse> sellerListings(UUID sellerId, int page, int size) {
        return CommonDtos.PageResponse.from(listingRepository.findBySeller_Id(sellerId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))), listingMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public CommonDtos.PageResponse<ListingDtos.ListingResponse> pending(int page, int size) {
        return CommonDtos.PageResponse.from(listingRepository.findByStatus(ListingStatus.PENDING_APPROVAL,
                PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "createdAt"))), listingMapper::toResponse);
    }

    private BicycleListing get(UUID id) {
        return listingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tin đăng"));
    }

    private BicycleListing ownedListing(UUID sellerId, UUID listingId) {
        BicycleListing listing = get(listingId);
        if (!listing.getSeller().getId().equals(sellerId)) {
            throw new BusinessException("Bạn không sở hữu tin đăng này", org.springframework.http.HttpStatus.FORBIDDEN);
        }
        return listing;
    }

    private Bicycle toBicycle(ListingDtos.BicycleRequest request, Brand brand) {
        Bicycle bicycle = new Bicycle();
        updateBicycle(bicycle, request, brand);
        return bicycle;
    }

    private void updateBicycle(Bicycle bicycle, ListingDtos.BicycleRequest request, Brand brand) {
        bicycle.setBrand(brand);
        bicycle.setModelName(request.modelName());
        bicycle.setManufactureYear(request.manufactureYear());
        bicycle.setFrameSize(request.frameSize());
        bicycle.setFrameMaterial(request.frameMaterial());
        bicycle.setWheelSize(request.wheelSize());
        bicycle.setColor(request.color());
        bicycle.setGroupset(request.groupset());
        bicycle.setBrakeType(request.brakeType());
        bicycle.setMileage(request.mileage());
        bicycle.setCondition(request.condition());
        bicycle.setUsageHistory(request.usageHistory());
        bicycle.setRepairHistory(request.repairHistory());
    }

    private void apply(BicycleListing listing, ListingDtos.ListingRequest request) {
        listing.setTitle(request.title().trim());
        listing.setDescription(request.description().trim());
        listing.setPrice(request.price());
        listing.setNegotiable(request.negotiable());
        listing.setLocation(request.location().trim());
    }

    private void saveMedia(BicycleListing listing, ListingDtos.ListingRequest request) {
        request.media().forEach(item -> {
            ListingMedia media = new ListingMedia();
            media.setListing(listing);
            media.setMediaUrl(item.mediaUrl());
            media.setMediaType(item.mediaType());
            media.setDisplayOrder(item.displayOrder());
            media.setThumbnail(item.thumbnail());
            mediaRepository.save(media);
        });
    }
}
