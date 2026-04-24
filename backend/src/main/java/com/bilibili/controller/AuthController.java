package com.bilibili.controller;

import com.bilibili.dto.ApiResponse;
import com.bilibili.dto.LoginRequest;
import com.bilibili.dto.RegisterRequest;
import com.bilibili.dto.UserResponse;
import com.bilibili.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @PostMapping("/login")
    public ApiResponse<UserResponse> login(@RequestBody LoginRequest request) {
        try {
            UserResponse response = authService.login(request);
            return ApiResponse.success("Login successful", response);
        } catch (Exception e) {
            return ApiResponse.error("Login failed: " + e.getMessage());
        }
    }
    
    @PostMapping("/register")
    public ApiResponse<UserResponse> register(@RequestBody RegisterRequest request) {
        try {
            UserResponse response = authService.register(request);
            return ApiResponse.success("Register successful", response);
        } catch (Exception e) {
            return ApiResponse.error("Register failed: " + e.getMessage());
        }
    }
}
