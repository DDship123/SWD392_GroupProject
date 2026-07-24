package com.sportbike.marketplace.service;

import com.sportbike.marketplace.dto.CommonDtos;
import com.sportbike.marketplace.dto.TrustDtos;
import com.sportbike.marketplace.entity.Dispute;
import com.sportbike.marketplace.entity.DisputeEvidence;
import com.sportbike.marketplace.entity.Order;
import com.sportbike.marketplace.entity.User;
import com.sportbike.marketplace.enums.DisputeStatus;
import com.sportbike.marketplace.enums.NotificationType;
import com.sportbike.marketplace.enums.OrderStatus;
import com.sportbike.marketplace.exception.BusinessException;
import com.sportbike.marketplace.exception.ResourceNotFoundException;
import com.sportbike.marketplace.mapper.TrustMapper;
import com.sportbike.marketplace.repository.DisputeEvidenceRepository;
import com.sportbike.marketplace.repository.DisputeRepository;
import com.sportbike.marketplace.repository.OrderRepository;
import com.sportbike.marketplace.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public interface DisputeService {
    TrustDtos.DisputeResponse open(UUID userId, TrustDtos.OpenDisputeRequest request);
    TrustDtos.DisputeResponse addEvidence(UUID userId, UUID disputeId,
                                                 TrustDtos.AddEvidenceRequest request);
    TrustDtos.DisputeResponse review(UUID adminId, UUID disputeId);
    TrustDtos.DisputeResponse resolve(UUID adminId, UUID disputeId,
                                             TrustDtos.ResolveDisputeRequest request);
    TrustDtos.DisputeResponse getMine(UUID userId, UUID disputeId);
    CommonDtos.PageResponse<TrustDtos.DisputeResponse> openDisputes(int page, int size);
}
