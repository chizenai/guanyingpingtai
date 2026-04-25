package com.bilibili.controller;

import com.bilibili.dto.ApiResponse;
import com.bilibili.dto.VideoActionDTO;
import com.bilibili.entity.User;
import com.bilibili.service.AuthService;
import com.bilibili.service.VideoActionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/videos")
public class VideoActionController {
    
    @Autowired
    private VideoActionService videoActionService;
    
    @Autowired
    private AuthService authService;
    
    @GetMapping("/{videoId}/actions")
    public ApiResponse<VideoActionDTO> getVideoActions(@PathVariable Long videoId) {
        try {
            User currentUser = authService.getCurrentUser();
            VideoActionDTO actions = videoActionService.getVideoActions(videoId, currentUser);
            return ApiResponse.success(actions);
        } catch (Exception e) {
            return ApiResponse.error("获取视频状态失败: " + e.getMessage());
        }
    }
    
    @PostMapping("/{videoId}/like")
    public ApiResponse<Map<String, Object>> toggleLike(@PathVariable Long videoId) {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            return ApiResponse.error("请先登录");
        }
        
        try {
            boolean isLiked = videoActionService.toggleLike(videoId, currentUser);
            return ApiResponse.success(isLiked ? "点赞成功" : "取消点赞成功", 
                Map.of("isLiked", isLiked));
        } catch (Exception e) {
            return ApiResponse.error("操作失败: " + e.getMessage());
        }
    }
    
    @PostMapping("/{videoId}/coin")
    public ApiResponse<Map<String, Object>> giveCoin(
            @PathVariable Long videoId,
            @RequestParam(required = false, defaultValue = "1") Integer count) {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            return ApiResponse.error("请先登录");
        }
        
        try {
            boolean success = videoActionService.giveCoin(videoId, currentUser, count);
            return ApiResponse.success("投币成功", Map.of("success", success));
        } catch (Exception e) {
            return ApiResponse.error("投币失败: " + e.getMessage());
        }
    }
    
    @PostMapping("/{videoId}/favorite")
    public ApiResponse<Map<String, Object>> toggleFavorite(
            @PathVariable Long videoId,
            @RequestParam(required = false) Long folderId) {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            return ApiResponse.error("请先登录");
        }
        
        try {
            boolean isFavorited = videoActionService.toggleFavorite(videoId, currentUser, folderId);
            return ApiResponse.success(isFavorited ? "收藏成功" : "取消收藏成功",
                Map.of("isFavorited", isFavorited));
        } catch (Exception e) {
            return ApiResponse.error("操作失败: " + e.getMessage());
        }
    }
}
