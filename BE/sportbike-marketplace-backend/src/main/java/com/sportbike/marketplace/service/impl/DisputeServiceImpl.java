package com.sportbike.marketplace.service.impl;

import com.sportbike.marketplace.service.DisputeService;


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
import com.sportbike.marketplace.service.NotificationService;
import com.sportbike.marketplace.service.OrderService;
import com.sportbike.marketplace.service.PaymentService;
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
public class DisputeServiceImpl implements DisputeService {
    private final DisputeRepository disputeRepository;
    private final DisputeEvidenceRepository evidenceRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final OrderService orderService;
    private final PaymentService paymentService;
    private final TrustMapper trustMapper;
    private final NotificationService notificationService;

    @Transactional
    public TrustDtos.DisputeResponse open(UUID userId, TrustDtos.OpenDisputeRequest request) {
        Order order = orderService.requireOrder(request.orderId());
        if (!order.getBuyer().getId().equals(userId) && !order.getSeller().getId().equals(userId)) {
            throw new BusinessException("Bạn không thuộc đơn hàng này", HttpStatus.FORBIDDEN);
        }
        if (order.getStatus() != OrderStatus.PROCESSING && order.getStatus() != OrderStatus.DELIVERED) {
            throw new BusinessException("Chỉ mở tranh chấp khi đơn đang xử lý hoặc đã giao");
        }
        if (disputeRepository.findByOrder_Id(order.getId()).isPresent()) {
            throw new BusinessException("Đơn hàng đã có tranh chấp", HttpStatus.CONFLICT);
        }
        Dispute dispute = new Dispute();
        dispute.setOrder(order);
        dispute.setOpenedBy(user(userId));
        dispute.setReason(request.reason());
        dispute.setDescription(request.description());
        dispute.setStatus(DisputeStatus.OPEN);
        dispute.setOpenedAt(LocalDateTime.now());
        order.setStatus(OrderStatus.DISPUTED);
        orderRepository.save(order);
        dispute = disputeRepository.save(dispute);
        User other = order.getBuyer().getId().equals(userId) ? order.getSeller() : order.getBuyer();
        notificationService.send(other, "Đơn hàng có tranh chấp", dispute.getReason(),
                NotificationType.DISPUTE, dispute.getId());
        return trustMapper.dispute(dispute);
    }

    @Transactional
    public TrustDtos.DisputeResponse addEvidence(UUID userId, UUID disputeId,
                                                 TrustDtos.AddEvidenceRequest request) {
        Dispute dispute = get(disputeId);
        Order order = dispute.getOrder();
        if (!order.getBuyer().getId().equals(userId) && !order.getSeller().getId().equals(userId)) {
            throw new BusinessException("Bạn không thuộc tranh chấp này", HttpStatus.FORBIDDEN);
        }
        if (dispute.getStatus() == DisputeStatus.RESOLVED || dispute.getStatus() == DisputeStatus.CLOSED) {
            throw new BusinessException("Tranh chấp đã kết thúc");
        }
        dispute.setStatus(DisputeStatus.EVIDENCE_COLLECTION);
        DisputeEvidence evidence = new DisputeEvidence();
        evidence.setDispute(dispute);
        evidence.setSubmittedBy(user(userId));
        evidence.setEvidenceType(request.evidenceType());
        evidence.setDescription(request.description());
        evidence.setFileUrl(request.fileUrl());
        evidence.setSubmittedAt(LocalDateTime.now());
        evidenceRepository.save(evidence);
        return trustMapper.dispute(disputeRepository.save(dispute));
    }

    @Transactional
    public TrustDtos.DisputeResponse review(UUID adminId, UUID disputeId) {
        Dispute dispute = get(disputeId);
        dispute.setStatus(DisputeStatus.UNDER_REVIEW);
        dispute.setResolvedByAdmin(user(adminId));
        return trustMapper.dispute(disputeRepository.save(dispute));
    }

    @Transactional
    public TrustDtos.DisputeResponse resolve(UUID adminId, UUID disputeId,
                                             TrustDtos.ResolveDisputeRequest request) {
        Dispute dispute = get(disputeId);
        if (dispute.getStatus() == DisputeStatus.CLOSED) {
            throw new BusinessException("Tranh chấp đã đóng");
        }
        dispute.setResolvedByAdmin(user(adminId));
        dispute.setResolution(request.resolution());
        dispute.setRefundAmount(request.refundAmount());
        dispute.setResolvedAt(LocalDateTime.now());
        dispute.setStatus(request.closeAfterResolution() ? DisputeStatus.CLOSED : DisputeStatus.RESOLVED);
        if (request.refundAmount() != null && request.refundAmount().compareTo(BigDecimal.ZERO) > 0) {
            paymentService.refund(dispute.getOrder(), request.refundAmount(), request.resolution());
        } else {
            dispute.getOrder().setStatus(OrderStatus.COMPLETED);
            orderRepository.save(dispute.getOrder());
        }
        notificationService.send(dispute.getOrder().getBuyer(), "Tranh chấp đã được giải quyết",
                request.resolution(), NotificationType.DISPUTE, disputeId);
        notificationService.send(dispute.getOrder().getSeller(), "Tranh chấp đã được giải quyết",
                request.resolution(), NotificationType.DISPUTE, disputeId);
        return trustMapper.dispute(disputeRepository.save(dispute));
    }

    @Transactional(readOnly = true)
    public TrustDtos.DisputeResponse getMine(UUID userId, UUID disputeId) {
        Dispute dispute = get(disputeId);
        if (!dispute.getOrder().getBuyer().getId().equals(userId)
                && !dispute.getOrder().getSeller().getId().equals(userId)) {
            throw new BusinessException("Bạn không thuộc tranh chấp này", HttpStatus.FORBIDDEN);
        }
        return trustMapper.dispute(dispute);
    }

    @Transactional(readOnly = true)
    public CommonDtos.PageResponse<TrustDtos.DisputeResponse> openDisputes(int page, int size) {
        return CommonDtos.PageResponse.from(disputeRepository.findByStatus(DisputeStatus.OPEN,
                PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "openedAt"))), trustMapper::dispute);
    }

    private Dispute get(UUID id) {
        return disputeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tranh chấp"));
    }

    private User user(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));
    }
}
