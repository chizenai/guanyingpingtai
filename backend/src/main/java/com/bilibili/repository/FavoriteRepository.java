package com.bilibili.repository;

import com.bilibili.entity.Favorite;
import com.bilibili.entity.User;
import com.bilibili.entity.Video;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    
    Optional<Favorite> findByVideoAndUser(Video video, User user);
    
    boolean existsByVideoAndUser(Video video, User user);
    
    List<Favorite> findByUserOrderByCreatedAtDesc(User user);
    
    Page<Favorite> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    
    List<Favorite> findByFolderIdOrderByCreatedAtDesc(Long folderId);
    
    Page<Favorite> findByFolderIdOrderByCreatedAtDesc(Long folderId, Pageable pageable);
    
    Long countByUser(User user);
    
    Long countByVideo(Video video);
    
    void deleteByVideoAndUser(Video video, User user);
}
