package com.bilibili.controller;

import com.bilibili.dto.ApiResponse;
import com.bilibili.dto.CommentDTO;
import com.bilibili.dto.CreateCommentRequest;
import com.bilibili.entity.User;
import com.bilibili.service.AuthService;
import com.bilibili.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comments")
public class CommentController {
    
    @Autowired
    private CommentService commentService;
    
    @Autowired
    private AuthService authService;
    
    @GetMapping("/video/{videoId}")
    public ApiResponse<Page<CommentDTO>> getComments(
            @PathVariable Long videoId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        User currentUser = authService.getCurrentUser();
        Page<CommentDTO> comments = commentService.getRootComments(videoId, pageable, currentUser);
        
        return ApiResponse.success(comments);
    }
    
    @GetMapping("/{commentId}/replies")
    public ApiResponse<List<CommentDTO>> getReplies(
            @PathVariable Long commentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").ascending());
        User currentUser = authService.getCurrentUser();
        List<CommentDTO> replies = commentService.getReplies(commentId, pageable, currentUser);
        
        return ApiResponse.success(replies);
    }
    
    @PostMapping
    public ApiResponse<CommentDTO> createComment(@RequestBody CreateCommentRequest request) {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            return ApiResponse.error("请先登录");
        }
        
        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            return ApiResponse.error("评论内容不能为空");
        }
        
        try {
            CommentDTO comment = commentService.createComment(request, currentUser);
            return ApiResponse.success("评论成功", comment);
        } catch (Exception e) {
            return ApiResponse.error("评论失败: " + e.getMessage());
        }
    }
    
    @PostMapping("/{commentId}/like")
    public ApiResponse<Map<String, Object>> toggleLike(@PathVariable Long commentId) {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            return ApiResponse.error("请先登录");
        }
        
        try {
            boolean isLiked = commentService.toggleCommentLike(commentId, currentUser);
            return ApiResponse.success(isLiked ? "点赞成功" : "取消点赞成功",
                Map.of("isLiked", isLiked));
        } catch (Exception e) {
            return ApiResponse.error("操作失败: " + e.getMessage());
        }
    }
}
