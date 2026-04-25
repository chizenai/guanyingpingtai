package com.bilibili.repository;

import com.bilibili.entity.User;
import com.bilibili.entity.Video;
import com.bilibili.entity.VideoProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VideoProgressRepository extends JpaRepository<VideoProgress, Long> {
    
    Optional<VideoProgress> findByVideoAndUser(Video video, User user);
    
    Optional<VideoProgress> findByVideoIdAndUserId(Long videoId, Long userId);
    
    boolean existsByVideoAndUser(Video video, User user);
}
