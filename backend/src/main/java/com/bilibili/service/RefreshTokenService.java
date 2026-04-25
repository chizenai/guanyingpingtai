package com.bilibili.service;

import com.bilibili.dto.LoginResponse;
import com.bilibili.entity.RefreshToken;
import com.bilibili.entity.User;
import com.bilibili.repository.RefreshTokenRepository;
import com.bilibili.security.JwtTokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class RefreshTokenService {
    
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;
    
    @Autowired
    private JwtTokenUtil jwtTokenUtil;
    
    @Value("${jwt.expiration:86400000}")
    private Long jwtExpiration;
    
    @Value("${jwt.refresh-expiration:604800000}")
    private Long refreshTokenExpiration;
    
    @Transactional
    public RefreshToken createRefreshToken(User user) {
        refreshTokenRepository.deleteByUser(user);
        
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setUser(user);
        refreshToken.setExpiryDate(LocalDateTime.now().plusSeconds(refreshTokenExpiration / 1000));
        refreshToken.setRevoked(false);
        
        return refreshTokenRepository.save(refreshToken);
    }
    
    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }
    
    public boolean verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(token);
            return false;
        }
        return true;
    }
    
    @Transactional
    public LoginResponse refreshAccessToken(String refreshTokenStr) {
        Optional<RefreshToken> tokenOpt = refreshTokenRepository.findByToken(refreshTokenStr);
        
        if (tokenOpt.isEmpty()) {
            throw new RuntimeException("Invalid refresh token");
        }
        
        RefreshToken refreshToken = tokenOpt.get();
        
        if (!verifyExpiration(refreshToken)) {
            throw new RuntimeException("Refresh token has expired");
        }
        
        if (refreshToken.getRevoked()) {
            throw new RuntimeException("Refresh token has been revoked");
        }
        
        User user = refreshToken.getUser();
        String newAccessToken = jwtTokenUtil.generateToken(user.getUsername(), user.getId());
        RefreshToken newRefreshToken = createRefreshToken(user);
        
        LoginResponse response = new LoginResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setEmail(user.getEmail());
        response.setToken(newAccessToken);
        response.setRefreshToken(newRefreshToken.getToken());
        response.setTokenExpiresIn(jwtExpiration);
        response.setRefreshTokenExpiresIn(refreshTokenExpiration);
        
        return response;
    }
    
    @Transactional
    public void deleteByUser(User user) {
        refreshTokenRepository.deleteByUser(user);
    }
}
