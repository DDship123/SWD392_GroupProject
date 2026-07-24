package com.sportbike.marketplace.service;

import com.sportbike.marketplace.dto.CommonDtos;
import com.sportbike.marketplace.dto.TrustDtos;
import java.util.UUID;

public interface ViolationReportService {
    TrustDtos.ViolationReportResponse create(UUID reporterId,
                                                    TrustDtos.CreateViolationReportRequest request);
    TrustDtos.ViolationReportResponse resolve(UUID adminId, UUID reportId,
                                                     TrustDtos.ResolveViolationReportRequest request);
    CommonDtos.PageResponse<TrustDtos.ViolationReportResponse> pending(int page, int size);
}
