package com.bilibili.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateCommentRequest {
    private Long videoId;
    private String content;
    private Long parentId;
    private Long replyToId;
}
