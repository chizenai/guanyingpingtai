package com.bilibili.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SendDanmakuRequest {
    private Long videoId;
    private Double time;
    private String content;
    private String color;
    private String type;
    private Integer fontSize;
}
