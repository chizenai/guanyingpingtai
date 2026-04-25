package com.bilibili.controller;

import com.bilibili.dto.ApiResponse;
import com.bilibili.dto.UserDTO;
import com.bilibili.entity.User;
import com.bilibili.repository.UserRepository;
import com.bilibili.service.AuthService;
import com.bilibili.service.FollowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class FollowController {
    
    @Autowired
    private FollowService followService;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private AuthService authService;
    
    @GetMapping("/{userId}/followings")
    public ApiResponse<Page<UserDTO>> getFollowings(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        User currentUser = authService.getCurrentUser();
        Page<UserDTO> followings = followService.getFollowings(user, pageable, currentUser);
        
        return ApiResponse.success(followings);
    }
    
    @GetMapping("/{userId}/followers")
    public ApiResponse<Page<UserDTO>> getFollowers(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        User currentUser = authService.getCurrentUser();
        Page<UserDTO> followers = followService.getFollowers(user, pageable, currentUser);
        
        return ApiResponse.success(followers);
    }
    
    @PostMapping("/{followingId}/follow")
    public ApiResponse<Map<String, Object>> toggleFollow(@PathVariable Long followingId) {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            return ApiResponse.error("请先登录");
        }
        
        try {
            boolean isFollowing = followService.toggleFollow(currentUser, followingId);
            return ApiResponse.success(isFollowing ? "关注成功" : "取消关注成功",
                Map.of("isFollowing", isFollowing));
        } catch (Exception e) {
            return ApiResponse.error("操作失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/{userId}/stats")
    public ApiResponse<Map<String, Object>> getUserStats(@PathVariable Long userId) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            User currentUser = authService.getCurrentUser();
            Long followerCount = followService.getFollowerCount(user);
            Long followingCount = followService.getFollowingCount(user);
            
            boolean isFollowed = false;
            if (currentUser != null && !currentUser.getId().equals(userId)) {
                isFollowed = followService.isFollowing(currentUser, user);
            }
            
            return ApiResponse.success(Map.of(
                "followerCount", followerCount,
                "followingCount", followingCount,
                "isFollowed", isFollowed
            ));
        } catch (Exception e) {
            return ApiResponse.error("获取用户统计失败: " + e.getMessage());
        }
    }
}
