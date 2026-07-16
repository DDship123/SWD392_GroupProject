package com.sportbike.marketplace.controller;

import com.sportbike.marketplace.dto.CommonDtos;
import com.sportbike.marketplace.dto.InspectionDtos;
import com.sportbike.marketplace.security.SecurityUtils;
import com.sportbike.marketplace.service.InspectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/inspections")
@RequiredArgsConstructor
public class InspectionController {
    private final InspectionService inspectionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('BUYER','SELLER')")
    public ResponseEntity<InspectionDtos.InspectionResponse> create(
            @Valid @RequestBody InspectionDtos.CreateInspectionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(inspectionService.create(SecurityUtils.currentUserId(), request));
    }

    @GetMapping("/mine")
    public CommonDtos.PageResponse<InspectionDtos.InspectionResponse> mine(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return inspectionService.mine(SecurityUtils.currentUserId(), page, Math.min(size, 50));
    }

    @GetMapping("/available")
    @PreAuthorize("hasRole('INSPECTOR')")
    public CommonDtos.PageResponse<InspectionDtos.InspectionResponse> available(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return inspectionService.available(page, Math.min(size, 50));
    }

    @PostMapping("/{id}/accept")
    @PreAuthorize("hasRole('INSPECTOR')")
    public InspectionDtos.InspectionResponse accept(@PathVariable UUID id) {
        return inspectionService.accept(SecurityUtils.currentUserId(), id);
    }

    @PostMapping("/{id}/schedule")
    @PreAuthorize("hasRole('INSPECTOR')")
    public InspectionDtos.InspectionResponse schedule(@PathVariable UUID id,
                                                      @Valid @RequestBody InspectionDtos.ScheduleRequest request) {
        return inspectionService.schedule(SecurityUtils.currentUserId(), id, request);
    }

    @PostMapping("/{id}/start")
    @PreAuthorize("hasRole('INSPECTOR')")
    public InspectionDtos.InspectionResponse start(@PathVariable UUID id) {
        return inspectionService.start(SecurityUtils.currentUserId(), id);
    }

    @PostMapping("/{id}/report")
    @PreAuthorize("hasRole('INSPECTOR')")
    public InspectionDtos.InspectionResponse report(
            @PathVariable UUID id,
            @Valid @RequestBody InspectionDtos.SubmitReportRequest request) {
        return inspectionService.submitReport(SecurityUtils.currentUserId(), id, request);
    }
}
