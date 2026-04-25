package com.bilibili.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {
    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String email;
    private Long followerCount;
    private Long followingCount;
    private Long videoCount;
    private Boolean isFollowed;
}
