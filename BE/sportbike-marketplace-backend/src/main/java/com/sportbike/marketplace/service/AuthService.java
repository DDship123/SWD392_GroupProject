package com.sportbike.marketplace.service;

import com.sportbike.marketplace.dto.AuthDtos;
import java.util.UUID;

public interface AuthService {
    AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request);
    AuthDtos.AuthResponse login(AuthDtos.LoginRequest request);
    AuthDtos.UserResponse me(UUID userId);
}
