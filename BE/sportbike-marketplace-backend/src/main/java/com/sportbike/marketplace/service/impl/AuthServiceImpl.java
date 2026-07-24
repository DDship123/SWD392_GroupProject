package com.sportbike.marketplace.service.impl;

import com.sportbike.marketplace.service.AuthService;


import com.sportbike.marketplace.dto.AuthDtos;
import com.sportbike.marketplace.entity.BuyerProfile;
import com.sportbike.marketplace.entity.SellerProfile;
import com.sportbike.marketplace.entity.User;
import com.sportbike.marketplace.entity.Wishlist;
import com.sportbike.marketplace.enums.UserRole;
import com.sportbike.marketplace.enums.UserStatus;
import com.sportbike.marketplace.exception.BusinessException;
import com.sportbike.marketplace.exception.ResourceNotFoundException;
import com.sportbike.marketplace.mapper.UserMapper;
import com.sportbike.marketplace.repository.BuyerProfileRepository;
import com.sportbike.marketplace.repository.SellerProfileRepository;
import com.sportbike.marketplace.repository.UserRepository;
import com.sportbike.marketplace.repository.WishlistRepository;
import com.sportbike.marketplace.security.JwtService;
import com.sportbike.marketplace.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final BuyerProfileRepository buyerProfileRepository;
    private final SellerProfileRepository sellerProfileRepository;
    private final WishlistRepository wishlistRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    @Transactional
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        if (request.role() != UserRole.BUYER && request.role() != UserRole.SELLER) {
            throw new BusinessException("Đăng ký công khai chỉ hỗ trợ vai trò BUYER hoặc SELLER");
        }
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessException("Email đã được sử dụng", HttpStatus.CONFLICT);
        }
        if (request.phoneNumber() != null && !request.phoneNumber().isBlank()
                && userRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new BusinessException("Số điện thoại đã được sử dụng", HttpStatus.CONFLICT);
        }
        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setPhoneNumber(blankToNull(request.phoneNumber()));
        user.setRole(request.role());
        user.setStatus(UserStatus.ACTIVE);
        user = userRepository.save(user);

        if (request.role() == UserRole.BUYER) {
            BuyerProfile profile = new BuyerProfile();
            profile.setUser(user);
            buyerProfileRepository.save(profile);
            Wishlist wishlist = new Wishlist();
            wishlist.setBuyer(user);
            wishlistRepository.save(wishlist);
        } else {
            SellerProfile profile = new SellerProfile();
            profile.setUser(user);
            profile.setShopName(blankToNull(request.shopName()));
            sellerProfileRepository.save(profile);
        }
        return authResponse(user);
    }

    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                request.email().trim().toLowerCase(Locale.ROOT), request.password()));
        User user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản"));
        return authResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthDtos.UserResponse me(UUID userId) {
        return userMapper.toResponse(userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng")));
    }

    private AuthDtos.AuthResponse authResponse(User user) {
        String token = jwtService.generateToken(UserPrincipal.from(user));
        return new AuthDtos.AuthResponse(token, "Bearer", jwtService.getExpirationSeconds(),
                userMapper.toResponse(user));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
