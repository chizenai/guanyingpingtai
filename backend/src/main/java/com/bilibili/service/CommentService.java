package com.bilibili.service;

import com.bilibili.dto.CommentDTO;
import com.bilibili.dto.CreateCommentRequest;
import com.bilibili.dto.UserDTO;
import com.bilibili.entity.Comment;
import com.bilibili.entity.CommentLike;
import com.bilibili.entity.User;
import com.bilibili.entity.Video;
import com.bilibili.repository.CommentLikeRepository;
import com.bilibili.repository.CommentRepository;
import com.bilibili.repository.UserRepository;
import com.bilibili.repository.VideoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommentService {
    
    @Autowired
    private CommentRepository commentRepository;
    
    @Autowired
    private CommentLikeRepository commentLikeRepository;
    
    @Autowired
    private VideoRepository videoRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public Page<CommentDTO> getRootComments(Long videoId, Pageable pageable, User currentUser) {
        Page<Comment> comments = commentRepository.findRootCommentsByVideoId(videoId, pageable);
        return comments.map(comment -> convertToDTO(comment, currentUser, 2));
    }
    
    public List<CommentDTO> getReplies(Long parentId, Pageable pageable, User currentUser) {
        Page<Comment> replies = commentRepository.findRepliesByParentId(parentId, pageable);
        return replies.map(comment -> convertToDTO(comment, currentUser, 0)).getContent();
    }
    
    @Transactional
    public CommentDTO createComment(CreateCommentRequest request, User user) {
        Video video = videoRepository.findById(request.getVideoId())
                .orElseThrow(() -> new RuntimeException("Video not found"));
        
        Comment comment = new Comment();
        comment.setVideo(video);
        comment.setUser(user);
        comment.setContent(request.getContent());
        comment.setLikeCount(0L);
        comment.setIsTop(false);
        comment.setHasReplies(false);
        comment.setReplyCount(0);
        
        if (request.getParentId() != null) {
            Comment parent = commentRepository.findById(request.getParentId())
                    .orElseThrow(() -> new RuntimeException("Parent comment not found"));
            comment.setParent(parent);
            comment.setReplyTo(parent.getUser());
            
            if (request.getReplyToId() != null && !request.getReplyToId().equals(parent.getUser().getId())) {
                User replyTo = userRepository.findById(request.getReplyToId())
                        .orElse(null);
                if (replyTo != null) {
                    comment.setReplyTo(replyTo);
                }
            }
            
            parent.setHasReplies(true);
            parent.setReplyCount(parent.getReplyCount() + 1);
            commentRepository.save(parent);
        }
        
        comment = commentRepository.save(comment);
        return convertToDTO(comment, user, 0);
    }
    
    @Transactional
    public boolean toggleCommentLike(Long commentId, User user) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
        
        if (commentLikeRepository.existsByCommentAndUser(comment, user)) {
            commentLikeRepository.deleteByCommentAndUser(comment, user);
            comment.setLikeCount(Math.max(0, comment.getLikeCount() - 1));
            commentRepository.save(comment);
            return false;
        } else {
            CommentLike like = new CommentLike();
            like.setComment(comment);
            like.setUser(user);
            commentLikeRepository.save(like);
            comment.setLikeCount(comment.getLikeCount() + 1);
            commentRepository.save(comment);
            return true;
        }
    }
    
    private CommentDTO convertToDTO(Comment comment, User currentUser, int depth) {
        CommentDTO dto = new CommentDTO();
        dto.setId(comment.getId());
        dto.setVideoId(comment.getVideo() != null ? comment.getVideo().getId() : null);
        dto.setUser(convertToUserDTO(comment.getUser()));
        dto.setContent(comment.getContent());
        dto.setParentId(comment.getParent() != null ? comment.getParent().getId() : null);
        dto.setReplyTo(comment.getReplyTo() != null ? convertToUserDTO(comment.getReplyTo()) : null);
        dto.setLikeCount(comment.getLikeCount());
        dto.setIsTop(comment.getIsTop());
        dto.setHasReplies(comment.getHasReplies());
        dto.setReplyCount(comment.getReplyCount());
        dto.setCreatedAt(comment.getCreatedAt() != null ? comment.getCreatedAt().format(formatter) : null);
        
        if (currentUser != null) {
            dto.setIsLiked(commentLikeRepository.existsByCommentAndUser(comment, currentUser));
        } else {
            dto.setIsLiked(false);
        }
        
        if (depth > 0 && comment.getReplies() != null && !comment.getReplies().isEmpty()) {
            List<CommentDTO> replyDTOs = comment.getReplies().stream()
                    .limit(3)
                    .map(reply -> convertToDTO(reply, currentUser, depth - 1))
                    .collect(Collectors.toList());
            dto.setReplies(replyDTOs);
        } else {
            dto.setReplies(new ArrayList<>());
        }
        
        return dto;
    }
    
    private UserDTO convertToUserDTO(User user) {
        if (user == null) return null;
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setNickname(user.getNickname());
        dto.setAvatar(user.getAvatar());
        dto.setEmail(user.getEmail());
        return dto;
    }
}
