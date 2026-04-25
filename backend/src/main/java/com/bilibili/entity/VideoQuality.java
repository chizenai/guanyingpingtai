package com.bilibili.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.persistence.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "video_qualities")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class VideoQuality {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "video_id", nullable = false)
    private Video video;
    
    @Column(nullable = false, length = 20)
    private String quality;
    
    @Column(nullable = false, length = 50)
    private String qualityName;
    
    @Column(nullable = false)
    private Integer width;
    
    @Column(nullable = false)
    private Integer height;
    
    @Column(nullable = false)
    private Long bitrate;
    
    @Column(nullable = false, length = 500)
    private String videoUrl;
    
    private String audioUrl;
    
    private Integer sortOrder;
}
