package com.bilibili.repository;

import com.bilibili.entity.Comment;
import com.bilibili.entity.Video;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    
    @Query("SELECT c FROM Comment c WHERE c.video.id = :videoId AND c.parent IS NULL ORDER BY c.isTop DESC, c.createdAt DESC")
    Page<Comment> findRootCommentsByVideoId(@Param("videoId") Long videoId, Pageable pageable);
    
    @Query("SELECT c FROM Comment c WHERE c.parent.id = :parentId ORDER BY c.createdAt ASC")
    List<Comment> findRepliesByParentId(@Param("parentId") Long parentId);
    
    @Query("SELECT c FROM Comment c WHERE c.parent.id = :parentId ORDER BY c.createdAt ASC")
    Page<Comment> findRepliesByParentId(@Param("parentId") Long parentId, Pageable pageable);
    
    Long countByVideo(Video video);
    
    Long countByParentId(Long parentId);
    
    List<Comment> findByParentIdOrderByCreatedAtAsc(Long parentId);
}
