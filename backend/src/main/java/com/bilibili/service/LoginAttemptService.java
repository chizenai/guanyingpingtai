package com.bilibili.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
public class LoginAttemptService {
    
    private static final String LOGIN_ATTEMPTS_KEY_PREFIX = "login_attempts:";
    private static final String LOCKED_KEY_PREFIX = "login_locked:";
    
    private final ConcurrentHashMap<String, AttemptInfo> attemptsCache = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> lockedCache = new ConcurrentHashMap<>();
    
    @Value("${login.max-failed-attempts:10}")
    private int maxFailedAttempts;
    
    @Value("${login.lock-duration-minutes:30}")
    private int lockDurationMinutes;
    
    public void recordFailedAttempt(String username) {
        String key = LOGIN_ATTEMPTS_KEY_PREFIX + username;
        
        AttemptInfo info = attemptsCache.computeIfAbsent(key, k -> new AttemptInfo());
        info.increment();
        
        if (info.getCount() >= maxFailedAttempts) {
            lockUser(username);
        }
    }
    
    public void resetAttempts(String username) {
        String attemptsKey = LOGIN_ATTEMPTS_KEY_PREFIX + username;
        String lockedKey = LOCKED_KEY_PREFIX + username;
        attemptsCache.remove(attemptsKey);
        lockedCache.remove(lockedKey);
    }
    
    private void lockUser(String username) {
        String lockedKey = LOCKED_KEY_PREFIX + username;
        lockedCache.put(lockedKey, System.currentTimeMillis() + lockDurationMinutes * 60 * 1000);
    }
    
    public boolean isLocked(String username) {
        String lockedKey = LOCKED_KEY_PREFIX + username;
        Long expireTime = lockedCache.get(lockedKey);
        
        if (expireTime == null) {
            return false;
        }
        
        if (System.currentTimeMillis() > expireTime) {
            lockedCache.remove(lockedKey);
            return false;
        }
        
        return true;
    }
    
    public int getRemainingAttempts(String username) {
        String attemptsKey = LOGIN_ATTEMPTS_KEY_PREFIX + username;
        AttemptInfo info = attemptsCache.get(attemptsKey);
        
        if (info == null) {
            return maxFailedAttempts;
        }
        
        if (System.currentTimeMillis() - info.getLastAttemptTime() > 5 * 60 * 1000) {
            attemptsCache.remove(attemptsKey);
            return maxFailedAttempts;
        }
        
        return Math.max(0, maxFailedAttempts - info.getCount());
    }
    
    @Scheduled(fixedRate = 60000)
    public void cleanUpExpiredEntries() {
        long now = System.currentTimeMillis();
        
        attemptsCache.entrySet().removeIf(entry -> 
            now - entry.getValue().getLastAttemptTime() > 10 * 60 * 1000
        );
        
        lockedCache.entrySet().removeIf(entry -> now > entry.getValue());
    }
    
    private static class AttemptInfo {
        private int count = 0;
        private long lastAttemptTime = System.currentTimeMillis();
        
        public void increment() {
            count++;
            lastAttemptTime = System.currentTimeMillis();
        }
        
        public int getCount() {
            return count;
        }
        
        public long getLastAttemptTime() {
            return lastAttemptTime;
        }
    }
}
