package com.bilibili.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class LoginAttemptService {
    
    private static final String LOGIN_ATTEMPTS_KEY_PREFIX = "login_attempts:";
    private static final String LOCKED_KEY_PREFIX = "login_locked:";
    
    @Autowired
    private StringRedisTemplate redisTemplate;
    
    @Value("${login.max-failed-attempts:5}")
    private int maxFailedAttempts;
    
    @Value("${login.lock-duration-minutes:30}")
    private int lockDurationMinutes;
    
    public void recordFailedAttempt(String username) {
        String attemptsKey = LOGIN_ATTEMPTS_KEY_PREFIX + username;
        
        Long attempts = redisTemplate.opsForValue().increment(attemptsKey);
        if (attempts == 1) {
            redisTemplate.expire(attemptsKey, 5, TimeUnit.MINUTES);
        }
        
        if (attempts >= maxFailedAttempts) {
            lockUser(username);
        }
    }
    
    public void resetAttempts(String username) {
        String attemptsKey = LOGIN_ATTEMPTS_KEY_PREFIX + username;
        String lockedKey = LOCKED_KEY_PREFIX + username;
        redisTemplate.delete(attemptsKey);
        redisTemplate.delete(lockedKey);
    }
    
    private void lockUser(String username) {
        String lockedKey = LOCKED_KEY_PREFIX + username;
        redisTemplate.opsForValue().set(lockedKey, "locked", lockDurationMinutes, TimeUnit.MINUTES);
    }
    
    public boolean isLocked(String username) {
        String lockedKey = LOCKED_KEY_PREFIX + username;
        return Boolean.TRUE.equals(redisTemplate.hasKey(lockedKey));
    }
    
    public int getRemainingAttempts(String username) {
        String attemptsKey = LOGIN_ATTEMPTS_KEY_PREFIX + username;
        String attempts = redisTemplate.opsForValue().get(attemptsKey);
        if (attempts == null) {
            return maxFailedAttempts;
        }
        return Math.max(0, maxFailedAttempts - Integer.parseInt(attempts));
    }
}
