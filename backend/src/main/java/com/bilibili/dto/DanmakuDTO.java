package com.bilibili.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DanmakuDTO {
    private Long id;
    private Long videoId;
    private Long userId;
    private Double time;
    private String content;
    private String color;
    private String type;
    private Integer fontSize;
    private Boolean isTop;
    private String createdAt;
}
