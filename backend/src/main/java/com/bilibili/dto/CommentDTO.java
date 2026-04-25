package com.bilibili.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CommentDTO {
    private Long id;
    private Long videoId;
    private UserDTO user;
    private String content;
    private Long parentId;
    private UserDTO replyTo;
    private List<CommentDTO> replies;
    private Long likeCount;
    private Boolean isLiked;
    private Boolean isTop;
    private Boolean hasReplies;
    private Integer replyCount;
    private String createdAt;
}
