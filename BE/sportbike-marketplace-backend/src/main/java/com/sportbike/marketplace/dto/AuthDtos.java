package com.sportbike.marketplace.dto;

import com.sportbike.marketplace.enums.UserRole;
import com.sportbike.marketplace.enums.UserStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.UUID;

public final class AuthDtos {
    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank @Size(max = 120) String fullName,
            @NotBlank @Email @Size(max = 180) String email,
            @NotBlank @Size(min = 8, max = 72) String password,
            @Pattern(regexp = "^$|^[0-9+() -]{8,20}$") String phoneNumber,
            @NotNull UserRole role,
            @Size(max = 120) String shopName
    ) {
    }

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {
    }

    public record UserResponse(
            UUID id,
            String fullName,
            String email,
            String phoneNumber,
            String avatarUrl,
            UserRole role,
            UserStatus status,
            LocalDateTime createdAt
    ) {
    }

    public record AuthResponse(String accessToken, String tokenType, long expiresInSeconds,
                               UserResponse user) {
    }
}
