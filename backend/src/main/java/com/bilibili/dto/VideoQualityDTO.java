package com.bilibili.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VideoQualityDTO {
    private String quality;
    private String qualityName;
    private Integer width;
    private Integer height;
    private Long bitrate;
    private String videoUrl;
}
