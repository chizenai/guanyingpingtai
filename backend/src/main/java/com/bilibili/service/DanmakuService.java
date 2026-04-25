package com.bilibili.service;

import com.bilibili.dto.DanmakuDTO;
import com.bilibili.dto.SendDanmakuRequest;
import com.bilibili.entity.Danmaku;
import com.bilibili.entity.User;
import com.bilibili.entity.Video;
import com.bilibili.repository.DanmakuRepository;
import com.bilibili.repository.VideoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DanmakuService {
    
    @Autowired
    private DanmakuRepository danmakuRepository;
    
    @Autowired
    private VideoRepository videoRepository;
    
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public List<DanmakuDTO> getDanmakusByVideoId(Long videoId) {
        List<Danmaku> danmakus = danmakuRepository.findByVideoIdOrderByTimeAsc(videoId);
        return danmakus.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<DanmakuDTO> getDanmakusByTimeRange(Long videoId, Double startTime, Double endTime) {
        List<Danmaku> danmakus = danmakuRepository.findByVideoIdAndTimeRange(videoId, startTime, endTime);
        return danmakus.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public DanmakuDTO sendDanmaku(SendDanmakuRequest request, User user) {
        Video video = videoRepository.findById(request.getVideoId())
                .orElseThrow(() -> new RuntimeException("Video not found"));
        
        Danmaku danmaku = new Danmaku();
        danmaku.setVideo(video);
        danmaku.setUser(user);
        danmaku.setTime(request.getTime());
        danmaku.setContent(request.getContent());
        danmaku.setColor(request.getColor() != null ? request.getColor() : "#ffffff");
        danmaku.setType(request.getType() != null ? request.getType() : "scroll");
        danmaku.setFontSize(request.getFontSize() != null ? request.getFontSize() : 25);
        danmaku.setIsTop(false);
        
        danmaku = danmakuRepository.save(danmaku);
        
        video.setDanmakuCount(video.getDanmakuCount() + 1);
        videoRepository.save(video);
        
        return convertToDTO(danmaku);
    }
    
    private DanmakuDTO convertToDTO(Danmaku danmaku) {
        DanmakuDTO dto = new DanmakuDTO();
        dto.setId(danmaku.getId());
        dto.setVideoId(danmaku.getVideo() != null ? danmaku.getVideo().getId() : null);
        dto.setUserId(danmaku.getUser() != null ? danmaku.getUser().getId() : null);
        dto.setTime(danmaku.getTime());
        dto.setContent(danmaku.getContent());
        dto.setColor(danmaku.getColor());
        dto.setType(danmaku.getType());
        dto.setFontSize(danmaku.getFontSize());
        dto.setIsTop(danmaku.getIsTop());
        if (danmaku.getCreatedAt() != null) {
            dto.setCreatedAt(danmaku.getCreatedAt().format(formatter));
        }
        return dto;
    }
}
