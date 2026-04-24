package com.bilibili.controller;

import com.bilibili.dto.ApiResponse;
import com.bilibili.entity.Video;
import com.bilibili.service.VideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/videos")
public class VideoController {
    
    @Autowired
    private VideoService videoService;
    
    @GetMapping("/banners")
    public ApiResponse<List<Video>> getBannerVideos() {
        List<Video> videos = videoService.getBannerVideos();
        return ApiResponse.success(videos);
    }
    
    @GetMapping("/hot")
    public ApiResponse<List<Video>> getHotVideos() {
        List<Video> videos = videoService.getHotVideos();
        return ApiResponse.success(videos);
    }
    
    @GetMapping("/recommended")
    public ApiResponse<List<Video>> getRecommendedVideos() {
        List<Video> videos = videoService.getRecommendedVideos();
        return ApiResponse.success(videos);
    }
    
    @GetMapping("/category/{categoryId}")
    public ApiResponse<Page<Video>> getVideosByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Video> videos = videoService.getVideosByCategory(categoryId, pageable);
        return ApiResponse.success(videos);
    }
    
    @GetMapping("/type/{videoType}")
    public ApiResponse<Page<Video>> getVideosByType(
            @PathVariable String videoType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Video> videos = videoService.getVideosByType(videoType, pageable);
        return ApiResponse.success(videos);
    }
    
    @GetMapping("/search")
    public ApiResponse<Page<Video>> searchVideos(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("viewCount").descending());
        Page<Video> videos = videoService.searchVideos(keyword, pageable);
        return ApiResponse.success(videos);
    }
    
    @GetMapping("/{id}")
    public ApiResponse<Video> getVideoById(@PathVariable Long id) {
        Video video = videoService.getVideoById(id);
        if (video != null) {
            videoService.incrementViewCount(id);
            return ApiResponse.success(video);
        }
        return ApiResponse.error("Video not found");
    }
}
