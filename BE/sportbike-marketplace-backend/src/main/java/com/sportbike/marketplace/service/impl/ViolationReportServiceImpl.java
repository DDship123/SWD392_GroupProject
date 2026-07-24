package com.sportbike.marketplace.service.impl;

import com.sportbike.marketplace.service.NotificationService;
import com.sportbike.marketplace.service.ViolationReportService;


import com.sportbike.marketplace.dto.CommonDtos;
import com.sportbike.marketplace.dto.TrustDtos;
import com.sportbike.marketplace.entity.BicycleListing;
import com.sportbike.marketplace.entity.User;
import com.sportbike.marketplace.entity.ViolationReport;
import com.sportbike.marketplace.enums.ListingStatus;
import com.sportbike.marketplace.enums.NotificationType;
import com.sportbike.marketplace.enums.ReportStatus;
import com.sportbike.marketplace.enums.UserStatus;
import com.sportbike.marketplace.exception.BusinessException;
import com.sportbike.marketplace.exception.ResourceNotFoundException;
import com.sportbike.marketplace.mapper.TrustMapper;
import com.sportbike.marketplace.repository.BicycleListingRepository;
import com.sportbike.marketplace.repository.UserRepository;
import com.sportbike.marketplace.repository.ViolationReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ViolationReportServiceImpl implements ViolationReportService {
    private final ViolationReportRepository reportRepository;
    private final UserRepository userRepository;
    private final BicycleListingRepository listingRepository;
    private final TrustMapper trustMapper;
    private final NotificationService notificationService;

    @Transactional
    public TrustDtos.ViolationReportResponse create(UUID reporterId,
                                                    TrustDtos.CreateViolationReportRequest request) {
        boolean listingTarget = request.targetListingId() != null;
        boolean userTarget = request.targetUserId() != null;
        if (listingTarget == userTarget) {
            throw new BusinessException("Phải chọn đúng một đối tượng: tin đăng hoặc người dùng");
        }
        ViolationReport report = new ViolationReport();
        report.setReporter(user(reporterId));
        if (listingTarget) {
            report.setTargetListing(listingRepository.findById(request.targetListingId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tin đăng")));
        } else {
            report.setTargetUser(user(request.targetUserId()));
        }
        report.setReason(request.reason());
        report.setDescription(request.description());
        report.setEvidenceUrl(request.evidenceUrl());
        return trustMapper.report(reportRepository.save(report));
    }

    @Transactional
    public TrustDtos.ViolationReportResponse resolve(UUID adminId, UUID reportId,
                                                     TrustDtos.ResolveViolationReportRequest request) {
        ViolationReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy báo cáo vi phạm"));
        if (report.getStatus() == ReportStatus.RESOLVED || report.getStatus() == ReportStatus.REJECTED) {
            throw new BusinessException("Báo cáo đã được xử lý");
        }
        report.setHandledByAdmin(user(adminId));
        report.setStatus(request.valid() ? ReportStatus.RESOLVED : ReportStatus.REJECTED);
        report.setAdminResponse(request.adminResponse());
        report.setResolvedAt(LocalDateTime.now());
        if (request.valid() && request.hideListing() && report.getTargetListing() != null) {
            BicycleListing listing = report.getTargetListing();
            listing.setStatus(ListingStatus.HIDDEN);
            listingRepository.save(listing);
            notificationService.send(listing.getSeller(), "Tin đăng đã bị ẩn",
                    request.adminResponse(), NotificationType.LISTING, listing.getId());
        }
        if (request.valid() && request.suspendUser() && report.getTargetUser() != null) {
            report.getTargetUser().setStatus(UserStatus.SUSPENDED);
            userRepository.save(report.getTargetUser());
        }
        return trustMapper.report(reportRepository.save(report));
    }

    @Transactional(readOnly = true)
    public CommonDtos.PageResponse<TrustDtos.ViolationReportResponse> pending(int page, int size) {
        return CommonDtos.PageResponse.from(reportRepository.findByStatus(ReportStatus.PENDING,
                PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "createdAt"))), trustMapper::report);
    }

    private User user(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));
    }
}
