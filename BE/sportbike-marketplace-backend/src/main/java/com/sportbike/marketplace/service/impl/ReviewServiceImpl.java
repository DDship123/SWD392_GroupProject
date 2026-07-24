package com.sportbike.marketplace.service.impl;

import com.sportbike.marketplace.service.OrderService;
import com.sportbike.marketplace.service.ReviewService;


import com.sportbike.marketplace.dto.CommonDtos;
import com.sportbike.marketplace.dto.TrustDtos;
import com.sportbike.marketplace.entity.Order;
import com.sportbike.marketplace.entity.Review;
import com.sportbike.marketplace.enums.OrderStatus;
import com.sportbike.marketplace.exception.BusinessException;
import com.sportbike.marketplace.mapper.TrustMapper;
import com.sportbike.marketplace.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {
    private final ReviewRepository reviewRepository;
    private final OrderService orderService;
    private final TrustMapper trustMapper;

    @Transactional
    public TrustDtos.ReviewResponse create(UUID buyerId, TrustDtos.CreateReviewRequest request) {
        Order order = orderService.requireOrder(request.orderId());
        if (!order.getBuyer().getId().equals(buyerId)) {
            throw new BusinessException("Chỉ Buyer của đơn hàng được đánh giá", HttpStatus.FORBIDDEN);
        }
        if (order.getStatus() != OrderStatus.COMPLETED) {
            throw new BusinessException("Chỉ có thể đánh giá đơn đã hoàn tất");
        }
        if (reviewRepository.findByOrder_Id(order.getId()).isPresent()) {
            throw new BusinessException("Đơn hàng đã được đánh giá", HttpStatus.CONFLICT);
        }
        Review review = new Review();
        review.setOrder(order);
        review.setReviewerBuyer(order.getBuyer());
        review.setReviewedSeller(order.getSeller());
        review.setRating(request.rating());
        review.setComment(request.comment());
        return trustMapper.review(reviewRepository.save(review));
    }

    @Transactional(readOnly = true)
    public CommonDtos.PageResponse<TrustDtos.ReviewResponse> bySeller(UUID sellerId, int page, int size) {
        return CommonDtos.PageResponse.from(reviewRepository.findByReviewedSeller_IdAndHiddenFalse(sellerId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))), trustMapper::review);
    }
}
