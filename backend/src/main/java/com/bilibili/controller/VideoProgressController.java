package com.bilibili.controller;

import com.bilibili.dto.ApiResponse;
import com.bilibili.dto.VideoProgressDTO;
import com.bilibili.entity.User;
import com.bilibili.service.AuthService;
import com.bilibili.service.VideoProgressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/videos")
public class VideoProgressController {
    
    @Autowired
    private VideoProgressService videoProgressService;
    
    @Autowired
    private AuthService authService;
    
    @GetMapping("/{videoId}/progress")
    public ApiResponse<VideoProgressDTO> getProgress(@PathVariable Long videoId) {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            return ApiResponse.error("请先登录");
        }
        
        try {
            VideoProgressDTO progress = videoProgressService.getProgress(videoId, currentUser);
            return ApiResponse.success(progress);
        } catch (Exception e) {
            return ApiResponse.error("获取进度失败: " + e.getMessage());
        }
    }
    
    @PostMapping("/{videoId}/progress")
    public ApiResponse<VideoProgressDTO> saveProgress(
            @PathVariable Long videoId,
            @RequestParam Double progress,
            @RequestParam(required = false) Integer duration) {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            return ApiResponse.error("请先登录");
        }
        
        try {
            VideoProgressDTO saved = videoProgressService.saveProgress(videoId, progress, duration, currentUser);
            return ApiResponse.success("保存成功", saved);
        } catch (Exception e) {
            return ApiResponse.error("保存失败: " + e.getMessage());
        }
    }
}
