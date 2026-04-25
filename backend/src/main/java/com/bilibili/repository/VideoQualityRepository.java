package com.bilibili.repository;

import com.bilibili.entity.Video;
import com.bilibili.entity.VideoQuality;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VideoQualityRepository extends JpaRepository<VideoQuality, Long> {
    
    List<VideoQuality> findByVideoOrderBySortOrderAsc(Video video);
    
    List<VideoQuality> findByVideoIdOrderBySortOrderAsc(Long videoId);
    
    Optional<VideoQuality> findByVideoAndQuality(Video video, String quality);
}
