package com.bilibili.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {
    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String email;
    private String token;
    private String refreshToken;
    private Long tokenExpiresIn;
    private Long refreshTokenExpiresIn;
}
