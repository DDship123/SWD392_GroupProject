package com.sportbike.marketplace.controller;

import com.sportbike.marketplace.dto.TrustDtos;
import com.sportbike.marketplace.security.SecurityUtils;
import com.sportbike.marketplace.service.ViolationReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/violation-reports")
@RequiredArgsConstructor
public class ViolationReportController {
    private final ViolationReportService reportService;

    @PostMapping
    public ResponseEntity<TrustDtos.ViolationReportResponse> create(
            @Valid @RequestBody TrustDtos.CreateViolationReportRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reportService.create(SecurityUtils.currentUserId(), request));
    }
}
