package com.sportbike.marketplace.controller;

import com.sportbike.marketplace.dto.TrustDtos;
import com.sportbike.marketplace.security.SecurityUtils;
import com.sportbike.marketplace.service.DisputeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/disputes")
@RequiredArgsConstructor
public class DisputeController {
    private final DisputeService disputeService;

    @PostMapping
    public ResponseEntity<TrustDtos.DisputeResponse> open(
            @Valid @RequestBody TrustDtos.OpenDisputeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(disputeService.open(SecurityUtils.currentUserId(), request));
    }

    @GetMapping("/{id}")
    public TrustDtos.DisputeResponse get(@PathVariable UUID id) {
        return disputeService.getMine(SecurityUtils.currentUserId(), id);
    }

    @PostMapping("/{id}/evidence")
    public TrustDtos.DisputeResponse addEvidence(
            @PathVariable UUID id,
            @Valid @RequestBody TrustDtos.AddEvidenceRequest request) {
        return disputeService.addEvidence(SecurityUtils.currentUserId(), id, request);
    }
}
