package com.bilibili.controller;

import com.bilibili.dto.ApiResponse;
import com.bilibili.dto.LoginRequest;
import com.bilibili.dto.LoginResponse;
import com.bilibili.dto.RefreshTokenRequest;
import com.bilibili.dto.RegisterRequest;
import com.bilibili.dto.UserResponse;
import com.bilibili.entity.User;
import com.bilibili.service.AuthService;
import com.bilibili.service.PasswordValidatorService;
import com.bilibili.service.RefreshTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private RefreshTokenService refreshTokenService;
    
    @Autowired
    private PasswordValidatorService passwordValidatorService;
    
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            return ApiResponse.success("Login successful", response);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @PostMapping("/register")
    public ApiResponse<UserResponse> register(@RequestBody RegisterRequest request) {
        try {
            UserResponse response = authService.register(request);
            return ApiResponse.success("Register successful", response);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @PostMapping("/refresh-token")
    public ApiResponse<LoginResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
        try {
            LoginResponse response = refreshTokenService.refreshAccessToken(request.getRefreshToken());
            return ApiResponse.success("Token refreshed", response);
        } catch (Exception e) {
            return ApiResponse.error("Refresh token failed: " + e.getMessage());
        }
    }
    
    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        User currentUser = authService.getCurrentUser();
        authService.logout(currentUser);
        return ApiResponse.success("Logged out successfully", null);
    }
    
    @GetMapping("/me")
    public ApiResponse<UserResponse> getCurrentUser() {
        User user = authService.getCurrentUser();
        if (user == null) {
            return ApiResponse.error("Not logged in");
        }
        
        UserResponse response = new UserResponse(
            user.getId(),
            user.getUsername(),
            user.getNickname(),
            user.getAvatar(),
            user.getEmail(),
            null
        );
        return ApiResponse.success(response);
    }
    
    @GetMapping("/password-requirements")
    public ApiResponse<List<String>> getPasswordRequirements() {
        List<String> requirements = passwordValidatorService.getRequirements();
        return ApiResponse.success(requirements);
    }
}
