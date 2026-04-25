package com.bilibili.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VideoActionDTO {
    private Long videoId;
    private Boolean isLiked;
    private Boolean isCoined;
    private Boolean isFavorited;
    private Boolean isFollowed;
    private Long likeCount;
    private Long coinCount;
    private Long favoriteCount;
}
