package com.bilibili.service;

import com.bilibili.dto.VideoQualityDTO;
import com.bilibili.entity.Video;
import com.bilibili.entity.VideoQuality;
import com.bilibili.repository.VideoQualityRepository;
import com.bilibili.repository.VideoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class VideoQualityService {
    
    @Autowired
    private VideoQualityRepository videoQualityRepository;
    
    @Autowired
    private VideoRepository videoRepository;
    
    public List<VideoQualityDTO> getVideoQualities(Long videoId) {
        List<VideoQuality> qualities = videoQualityRepository.findByVideoIdOrderBySortOrderAsc(videoId);
        
        if (qualities.isEmpty()) {
            Video video = videoRepository.findById(videoId).orElse(null);
            if (video != null && video.getVideoUrl() != null) {
                return generateDefaultQualities(video);
            }
        }
        
        return qualities.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    private List<VideoQualityDTO> generateDefaultQualities(Video video) {
        return List.of(
            new VideoQualityDTO("480p", "高清 480P", 854, 480, 1500000L, video.getVideoUrl()),
            new VideoQualityDTO("720p", "超清 720P", 1280, 720, 2500000L, video.getVideoUrl()),
            new VideoQualityDTO("1080p", "蓝光 1080P", 1920, 1080, 5000000L, video.getVideoUrl())
        );
    }
    
    private VideoQualityDTO convertToDTO(VideoQuality quality) {
        VideoQualityDTO dto = new VideoQualityDTO();
        dto.setQuality(quality.getQuality());
        dto.setQualityName(quality.getQualityName());
        dto.setWidth(quality.getWidth());
        dto.setHeight(quality.getHeight());
        dto.setBitrate(quality.getBitrate());
        dto.setVideoUrl(quality.getVideoUrl());
        return dto;
    }
}
