package com.bilibili.controller;

import com.bilibili.dto.ApiResponse;
import com.bilibili.dto.VideoQualityDTO;
import com.bilibili.service.VideoQualityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/videos")
public class VideoQualityController {
    
    @Autowired
    private VideoQualityService videoQualityService;
    
    @GetMapping("/{videoId}/qualities")
    public ApiResponse<List<VideoQualityDTO>> getVideoQualities(@PathVariable Long videoId) {
        try {
            List<VideoQualityDTO> qualities = videoQualityService.getVideoQualities(videoId);
            return ApiResponse.success(qualities);
        } catch (Exception e) {
            return ApiResponse.error("获取画质列表失败: " + e.getMessage());
        }
    }
}
