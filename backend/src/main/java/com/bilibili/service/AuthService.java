package com.bilibili.service;

import com.bilibili.dto.LoginRequest;
import com.bilibili.dto.LoginResponse;
import com.bilibili.dto.RegisterRequest;
import com.bilibili.dto.UserResponse;
import com.bilibili.entity.RefreshToken;
import com.bilibili.entity.User;
import com.bilibili.repository.UserRepository;
import com.bilibili.security.JwtTokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtTokenUtil jwtTokenUtil;
    
    @Autowired
    private LoginAttemptService loginAttemptService;
    
    @Autowired
    private PasswordValidatorService passwordValidatorService;
    
    @Autowired
    private RefreshTokenService refreshTokenService;
    
    @Value("${jwt.expiration:86400000}")
    private Long jwtExpiration;
    
    @Value("${jwt.refresh-expiration:604800000}")
    private Long refreshTokenExpiration;
    
    public LoginResponse login(LoginRequest request) {
        String username = request.getUsername();
        
        if (loginAttemptService.isLocked(username)) {
            throw new RuntimeException("账户已被锁定，请稍后再试");
        }
        
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, request.getPassword())
            );
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            loginAttemptService.resetAttempts(username);
            
            String token = jwtTokenUtil.generateToken(user.getUsername(), user.getId());
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);
            
            LoginResponse response = new LoginResponse();
            response.setId(user.getId());
            response.setUsername(user.getUsername());
            response.setNickname(user.getNickname());
            response.setAvatar(user.getAvatar());
            response.setEmail(user.getEmail());
            response.setToken(token);
            response.setRefreshToken(refreshToken.getToken());
            response.setTokenExpiresIn(jwtExpiration);
            response.setRefreshTokenExpiresIn(refreshTokenExpiration);
            
            return response;
            
        } catch (BadCredentialsException e) {
            loginAttemptService.recordFailedAttempt(username);
            int remaining = loginAttemptService.getRemainingAttempts(username);
            if (remaining > 0) {
                throw new RuntimeException("用户名或密码错误，剩余尝试次数: " + remaining);
            } else {
                throw new RuntimeException("用户名或密码错误，账户已被锁定");
            }
        }
    }
    
    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }
        
        passwordValidatorService.validate(request.getPassword());
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname() != null ? request.getNickname() : request.getUsername());
        user.setEmail(request.getEmail());
        user.setAvatar("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cartoon%20avatar%20cute%20anime%20style&image_size=square");
        
        user = userRepository.save(user);
        
        String token = jwtTokenUtil.generateToken(user.getUsername(), user.getId());
        
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getAvatar(),
                user.getEmail(),
                token
        );
    }
    
    @Transactional
    public void logout(User user) {
        if (user != null) {
            refreshTokenService.deleteByUser(user);
        }
        SecurityContextHolder.clearContext();
    }
    
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        String username = authentication.getName();
        return userRepository.findByUsername(username).orElse(null);
    }
}
