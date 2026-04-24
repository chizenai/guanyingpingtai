package com.bilibili.service;

import com.bilibili.entity.Video;
import com.bilibili.repository.VideoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VideoService {
    
    @Autowired
    private VideoRepository videoRepository;
    
    public List<Video> getBannerVideos() {
        return videoRepository.findByIsBannerTrueOrderByCreatedAtDesc();
    }
    
    public List<Video> getHotVideos() {
        return videoRepository.findByIsHotTrueOrderByViewCountDesc();
    }
    
    public List<Video> getRecommendedVideos() {
        return videoRepository.findTop12ByOrderByViewCountDesc();
    }
    
    public Page<Video> getVideosByCategory(Long categoryId, Pageable pageable) {
        return videoRepository.findByCategoryId(categoryId, pageable);
    }
    
    public Page<Video> getVideosByType(String videoType, Pageable pageable) {
        return videoRepository.findByVideoType(videoType, pageable);
    }
    
    public Page<Video> searchVideos(String keyword, Pageable pageable) {
        return videoRepository.searchByKeyword(keyword, pageable);
    }
    
    public Video getVideoById(Long id) {
        return videoRepository.findById(id).orElse(null);
    }
    
    public void incrementViewCount(Long id) {
        Video video = videoRepository.findById(id).orElse(null);
        if (video != null) {
            video.setViewCount(video.getViewCount() + 1);
            videoRepository.save(video);
        }
    }
}
