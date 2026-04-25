package com.bilibili.controller;

import com.bilibili.dto.ApiResponse;
import com.bilibili.dto.DanmakuDTO;
import com.bilibili.dto.SendDanmakuRequest;
import com.bilibili.entity.User;
import com.bilibili.service.AuthService;
import com.bilibili.service.DanmakuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/danmakus")
public class DanmakuController {
    
    @Autowired
    private DanmakuService danmakuService;
    
    @Autowired
    private AuthService authService;
    
    @GetMapping("/video/{videoId}")
    public ApiResponse<List<DanmakuDTO>> getDanmakusByVideoId(
            @PathVariable Long videoId,
            @RequestParam(required = false) Double startTime,
            @RequestParam(required = false) Double endTime) {
        
        List<DanmakuDTO> danmakus;
        if (startTime != null && endTime != null) {
            danmakus = danmakuService.getDanmakusByTimeRange(videoId, startTime, endTime);
        } else {
            danmakus = danmakuService.getDanmakusByVideoId(videoId);
        }
        
        return ApiResponse.success(danmakus);
    }
    
    @PostMapping
    public ApiResponse<DanmakuDTO> sendDanmaku(@RequestBody SendDanmakuRequest request) {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            return ApiResponse.error("请先登录");
        }
        
        try {
            DanmakuDTO danmaku = danmakuService.sendDanmaku(request, currentUser);
            return ApiResponse.success("发送成功", danmaku);
        } catch (Exception e) {
            return ApiResponse.error("发送失败: " + e.getMessage());
        }
    }
}
