package com.sportbike.marketplace.mapper;

import com.sportbike.marketplace.dto.AuthDtos;
import com.sportbike.marketplace.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public AuthDtos.UserResponse toResponse(User user) {
        return new AuthDtos.UserResponse(user.getId(), user.getFullName(), user.getEmail(),
                user.getPhoneNumber(), user.getAvatarUrl(), user.getRole(), user.getStatus(),
                user.getCreatedAt());
    }
}
