package com.bilibili.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VideoProgressDTO {
    private Long videoId;
    private Double progress;
    private Integer duration;
    private Boolean isCompleted;
    private String updatedAt;
}
