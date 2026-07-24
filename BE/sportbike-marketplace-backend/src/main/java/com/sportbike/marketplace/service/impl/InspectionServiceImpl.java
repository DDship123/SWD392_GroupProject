package com.sportbike.marketplace.service.impl;

import com.sportbike.marketplace.service.InspectionService;


import com.sportbike.marketplace.dto.CommonDtos;
import com.sportbike.marketplace.dto.InspectionDtos;
import com.sportbike.marketplace.entity.BicycleListing;
import com.sportbike.marketplace.entity.InspectionDetail;
import com.sportbike.marketplace.entity.InspectionMedia;
import com.sportbike.marketplace.entity.InspectionReport;
import com.sportbike.marketplace.entity.InspectionRequest;
import com.sportbike.marketplace.entity.User;
import com.sportbike.marketplace.enums.InspectionStatus;
import com.sportbike.marketplace.enums.NotificationType;
import com.sportbike.marketplace.enums.UserRole;
import com.sportbike.marketplace.exception.BusinessException;
import com.sportbike.marketplace.exception.ResourceNotFoundException;
import com.sportbike.marketplace.mapper.InspectionMapper;
import com.sportbike.marketplace.repository.BicycleListingRepository;
import com.sportbike.marketplace.repository.InspectionDetailRepository;
import com.sportbike.marketplace.repository.InspectionMediaRepository;
import com.sportbike.marketplace.repository.InspectionReportRepository;
import com.sportbike.marketplace.repository.InspectionRequestRepository;
import com.sportbike.marketplace.repository.UserRepository;
import com.sportbike.marketplace.service.NotificationService;
import com.sportbike.marketplace.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InspectionServiceImpl implements InspectionService {
    private static final BigDecimal DEFAULT_FEE = new BigDecimal("300000");

    private final InspectionRequestRepository requestRepository;
    private final InspectionReportRepository reportRepository;
    private final InspectionDetailRepository detailRepository;
    private final InspectionMediaRepository mediaRepository;
    private final BicycleListingRepository listingRepository;
    private final UserRepository userRepository;
    private final InspectionMapper inspectionMapper;
    private final NotificationService notificationService;

    @Transactional
    public InspectionDtos.InspectionResponse create(UUID requesterId,
                                                     InspectionDtos.CreateInspectionRequest request) {
        User requester = user(requesterId);
        BicycleListing listing = listingRepository.findById(request.listingId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tin đăng"));
        InspectionRequest entity = new InspectionRequest();
        entity.setRequester(requester);
        entity.setListing(listing);
        entity.setRequestedDate(LocalDateTime.now());
        entity.setScheduledDate(request.preferredDate());
        entity.setInspectionLocation(request.inspectionLocation());
        entity.setCustomerNote(request.customerNote());
        entity.setEstimatedFee(DEFAULT_FEE);
        entity.setStatus(InspectionStatus.REQUESTED);
        entity = requestRepository.save(entity);
        for (User inspector : userRepository.findByRole(UserRole.INSPECTOR)) {
            notificationService.send(inspector, "Yêu cầu kiểm định mới", listing.getTitle(),
                    NotificationType.INSPECTION, entity.getId());
        }
        return inspectionMapper.toResponse(entity);
    }

    @Transactional
    public InspectionDtos.InspectionResponse accept(UUID inspectorId, UUID requestId) {
        User inspector = user(inspectorId);
        if (inspector.getRole() != UserRole.INSPECTOR) {
            throw new BusinessException("Chỉ Inspector được nhận yêu cầu");
        }
        InspectionRequest request = get(requestId);
        if (request.getStatus() != InspectionStatus.REQUESTED) {
            throw new BusinessException("Yêu cầu đã được xử lý");
        }
        request.setInspector(inspector);
        request.setStatus(InspectionStatus.ASSIGNED);
        notificationService.send(request.getRequester(), "Inspector đã nhận yêu cầu",
                inspector.getFullName(), NotificationType.INSPECTION, requestId);
        return inspectionMapper.toResponse(requestRepository.save(request));
    }

    @Transactional
    public InspectionDtos.InspectionResponse schedule(UUID inspectorId, UUID requestId,
                                                       InspectionDtos.ScheduleRequest input) {
        InspectionRequest request = inspectorRequest(inspectorId, requestId);
        if (request.getStatus() != InspectionStatus.ASSIGNED) {
            throw new BusinessException("Yêu cầu chưa ở trạng thái ASSIGNED");
        }
        if (input.scheduledDate().isBefore(LocalDateTime.now())) {
            throw new BusinessException("Lịch kiểm định phải ở tương lai");
        }
        request.setScheduledDate(input.scheduledDate());
        request.setStatus(InspectionStatus.SCHEDULED);
        notificationService.send(request.getRequester(), "Đã lên lịch kiểm định",
                input.scheduledDate().toString(), NotificationType.INSPECTION, requestId);
        return inspectionMapper.toResponse(requestRepository.save(request));
    }

    @Transactional
    public InspectionDtos.InspectionResponse start(UUID inspectorId, UUID requestId) {
        InspectionRequest request = inspectorRequest(inspectorId, requestId);
        if (request.getStatus() != InspectionStatus.SCHEDULED) {
            throw new BusinessException("Yêu cầu chưa được lên lịch");
        }
        request.setStatus(InspectionStatus.INSPECTING);
        return inspectionMapper.toResponse(requestRepository.save(request));
    }

    @Transactional
    public InspectionDtos.InspectionResponse submitReport(UUID inspectorId, UUID requestId,
                                                           InspectionDtos.SubmitReportRequest input) {
        InspectionRequest request = inspectorRequest(inspectorId, requestId);
        if (request.getStatus() != InspectionStatus.INSPECTING
                && request.getStatus() != InspectionStatus.REPORT_PENDING) {
            throw new BusinessException("Yêu cầu chưa ở giai đoạn lập báo cáo");
        }
        if (reportRepository.findByRequest_Id(requestId).isPresent()) {
            throw new BusinessException("Yêu cầu đã có báo cáo", HttpStatus.CONFLICT);
        }
        InspectionReport report = new InspectionReport();
        report.setRequest(request);
        report.setReportCode(CodeGenerator.reportCode());
        report.setOverallScore(input.overallScore());
        report.setResult(input.result());
        report.setSummary(input.summary());
        report.setRecommendation(input.recommendation());
        report.setReportFileUrl(input.reportFileUrl());
        report.setInspectedAt(LocalDateTime.now());
        report = reportRepository.save(report);

        for (var item : input.details()) {
            InspectionDetail detail = new InspectionDetail();
            detail.setReport(report);
            detail.setComponentName(item.componentName());
            detail.setScore(item.score());
            detail.setConditionDescription(item.conditionDescription());
            detail.setIssueFound(item.issueFound());
            detail.setRecommendation(item.recommendation());
            detailRepository.save(detail);
        }
        if (input.media() != null) {
            for (var item : input.media()) {
                InspectionMedia media = new InspectionMedia();
                media.setReport(report);
                media.setMediaUrl(item.mediaUrl());
                media.setMediaType(item.mediaType());
                media.setDescription(item.description());
                mediaRepository.save(media);
            }
        }
        request.setStatus(InspectionStatus.COMPLETED);
        request = requestRepository.save(request);
        notificationService.send(request.getRequester(), "Kiểm định đã hoàn tất",
                "Kết quả: " + input.result(), NotificationType.INSPECTION, requestId);
        return inspectionMapper.toResponse(request);
    }

    @Transactional(readOnly = true)
    public CommonDtos.PageResponse<InspectionDtos.InspectionResponse> mine(UUID userId, int page, int size) {
        return CommonDtos.PageResponse.from(requestRepository.findByRequester_IdOrInspector_Id(userId, userId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))),
                inspectionMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public CommonDtos.PageResponse<InspectionDtos.InspectionResponse> available(int page, int size) {
        return CommonDtos.PageResponse.from(requestRepository.findByStatus(InspectionStatus.REQUESTED,
                PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "createdAt"))),
                inspectionMapper::toResponse);
    }

    private InspectionRequest inspectorRequest(UUID inspectorId, UUID requestId) {
        InspectionRequest request = get(requestId);
        if (request.getInspector() == null || !request.getInspector().getId().equals(inspectorId)) {
            throw new BusinessException("Bạn không được phân công yêu cầu này", HttpStatus.FORBIDDEN);
        }
        return request;
    }

    private InspectionRequest get(UUID id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu kiểm định"));
    }

    private User user(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));
    }
}
