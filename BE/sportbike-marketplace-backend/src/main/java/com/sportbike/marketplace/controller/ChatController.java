package com.sportbike.marketplace.controller;

import com.sportbike.marketplace.dto.ChatDtos;
import com.sportbike.marketplace.dto.CommonDtos;
import com.sportbike.marketplace.security.SecurityUtils;
import com.sportbike.marketplace.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/conversations")
@RequiredArgsConstructor
public class ChatController {
    private final ChatService chatService;

    @PostMapping
    public ResponseEntity<ChatDtos.ConversationResponse> create(
            @Valid @RequestBody ChatDtos.CreateConversationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(chatService.create(SecurityUtils.currentUserId(), request));
    }

    @GetMapping
    public List<ChatDtos.ConversationResponse> mine() {
        return chatService.mine(SecurityUtils.currentUserId());
    }

    @GetMapping("/{id}/messages")
    public CommonDtos.PageResponse<ChatDtos.MessageResponse> messages(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return chatService.messages(SecurityUtils.currentUserId(), id, page, Math.min(size, 100));
    }

    @PostMapping("/{id}/messages")
    public ChatDtos.MessageResponse send(@PathVariable UUID id,
                                         @Valid @RequestBody ChatDtos.SendMessageRequest request) {
        return chatService.send(SecurityUtils.currentUserId(), id, request);
    }
}
