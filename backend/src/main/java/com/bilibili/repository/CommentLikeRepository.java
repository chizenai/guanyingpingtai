package com.bilibili.repository;

import com.bilibili.entity.Comment;
import com.bilibili.entity.CommentLike;
import com.bilibili.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CommentLikeRepository extends JpaRepository<CommentLike, Long> {
    
    Optional<CommentLike> findByCommentAndUser(Comment comment, User user);
    
    boolean existsByCommentAndUser(Comment comment, User user);
    
    Long countByComment(Comment comment);
    
    void deleteByCommentAndUser(Comment comment, User user);
}
