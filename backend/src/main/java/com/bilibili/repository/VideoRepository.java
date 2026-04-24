package com.bilibili.repository;

import com.bilibili.entity.Video;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VideoRepository extends JpaRepository<Video, Long> {
    List<Video> findByIsBannerTrueOrderByCreatedAtDesc();
    
    List<Video> findByIsHotTrueOrderByViewCountDesc();
    
    Page<Video> findByCategoryId(Long categoryId, Pageable pageable);
    
    Page<Video> findByVideoType(String videoType, Pageable pageable);
    
    @Query("SELECT v FROM Video v WHERE LOWER(v.title) LIKE LOWER(CONCAT('%', ?1, '%'))")
    Page<Video> searchByKeyword(String keyword, Pageable pageable);
    
    List<Video> findTop12ByOrderByViewCountDesc();
    
    List<Video> findByUploaderIdOrderByCreatedAtDesc(Long uploaderId);
}
