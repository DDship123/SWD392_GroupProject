package com.sportbike.marketplace.service;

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

public interface InspectionService {
    InspectionDtos.InspectionResponse create(UUID requesterId,
                                                     InspectionDtos.CreateInspectionRequest request);
    InspectionDtos.InspectionResponse accept(UUID inspectorId, UUID requestId);
    InspectionDtos.InspectionResponse schedule(UUID inspectorId, UUID requestId,
                                                       InspectionDtos.ScheduleRequest input);
    InspectionDtos.InspectionResponse start(UUID inspectorId, UUID requestId);
    InspectionDtos.InspectionResponse submitReport(UUID inspectorId, UUID requestId,
                                                           InspectionDtos.SubmitReportRequest input);
    CommonDtos.PageResponse<InspectionDtos.InspectionResponse> mine(UUID userId, int page, int size);
    CommonDtos.PageResponse<InspectionDtos.InspectionResponse> available(int page, int size);
}
