package com.bilibili.service;

import com.bilibili.dto.VideoProgressDTO;
import com.bilibili.entity.User;
import com.bilibili.entity.Video;
import com.bilibili.entity.VideoProgress;
import com.bilibili.repository.VideoProgressRepository;
import com.bilibili.repository.VideoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Service
public class VideoProgressService {
    
    @Autowired
    private VideoProgressRepository videoProgressRepository;
    
    @Autowired
    private VideoRepository videoRepository;
    
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public VideoProgressDTO getProgress(Long videoId, User user) {
        Optional<VideoProgress> progressOpt = videoProgressRepository.findByVideoIdAndUserId(videoId, user.getId());
        
        if (progressOpt.isPresent()) {
            return convertToDTO(progressOpt.get());
        }
        
        VideoProgressDTO dto = new VideoProgressDTO();
        dto.setVideoId(videoId);
        dto.setProgress(0.0);
        dto.setDuration(0);
        dto.setIsCompleted(false);
        return dto;
    }
    
    @Transactional
    public VideoProgressDTO saveProgress(Long videoId, Double progress, Integer duration, User user) {
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new RuntimeException("Video not found"));
        
        Optional<VideoProgress> progressOpt = videoProgressRepository.findByVideoAndUser(video, user);
        
        VideoProgress videoProgress;
        if (progressOpt.isPresent()) {
            videoProgress = progressOpt.get();
            videoProgress.setProgress(progress);
            if (duration != null) {
                videoProgress.setDuration(duration);
            }
            if (progress >= 0.9) {
                videoProgress.setIsCompleted(true);
            }
        } else {
            videoProgress = new VideoProgress();
            videoProgress.setVideo(video);
            videoProgress.setUser(user);
            videoProgress.setProgress(progress);
            videoProgress.setDuration(duration);
            videoProgress.setIsCompleted(progress >= 0.9);
        }
        
        videoProgress = videoProgressRepository.save(videoProgress);
        return convertToDTO(videoProgress);
    }
    
    private VideoProgressDTO convertToDTO(VideoProgress progress) {
        VideoProgressDTO dto = new VideoProgressDTO();
        dto.setVideoId(progress.getVideo() != null ? progress.getVideo().getId() : null);
        dto.setProgress(progress.getProgress());
        dto.setDuration(progress.getDuration());
        dto.setIsCompleted(progress.getIsCompleted());
        dto.setUpdatedAt(progress.getUpdatedAt() != null ? progress.getUpdatedAt().format(formatter) : null);
        return dto;
    }
}
