package com.bilibili.repository;

import com.bilibili.entity.Danmaku;
import com.bilibili.entity.Video;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DanmakuRepository extends JpaRepository<Danmaku, Long> {
    
    List<Danmaku> findByVideoOrderByTimeAsc(Video video);
    
    List<Danmaku> findByVideoIdOrderByTimeAsc(Long videoId);
    
    @Query("SELECT d FROM Danmaku d WHERE d.video.id = :videoId AND d.time BETWEEN :startTime AND :endTime ORDER BY d.time ASC")
    List<Danmaku> findByVideoIdAndTimeRange(@Param("videoId") Long videoId, 
                                               @Param("startTime") Double startTime, 
                                               @Param("endTime") Double endTime);
    
    Long countByVideo(Video video);
}
