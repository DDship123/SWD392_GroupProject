package com.sportbike.marketplace.service;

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

public interface ReviewService {
    TrustDtos.ReviewResponse create(UUID buyerId, TrustDtos.CreateReviewRequest request);
    CommonDtos.PageResponse<TrustDtos.ReviewResponse> bySeller(UUID sellerId, int page, int size);
}
