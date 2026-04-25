package com.bilibili.repository;

import com.bilibili.entity.User;
import com.bilibili.entity.Video;
import com.bilibili.entity.VideoLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VideoLikeRepository extends JpaRepository<VideoLike, Long> {
    
    Optional<VideoLike> findByVideoAndUser(Video video, User user);
    
    boolean existsByVideoAndUser(Video video, User user);
    
    Long countByVideo(Video video);
    
    void deleteByVideoAndUser(Video video, User user);
}
