package com.bilibili.service;

import org.redisson.api.RRateLimiter;
import org.redisson.api.RateIntervalUnit;
import org.redisson.api.RateType;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class RateLimitService {
    
    private static final String DEFAULT_RATE_LIMITER_KEY = "rate_limit:default:";
    private static final String LOGIN_RATE_LIMITER_KEY = "rate_limit:login:";
    private static final String API_RATE_LIMITER_KEY = "rate_limit:api:";
    
    @Autowired
    private RedissonClient redissonClient;
    
    @Value("${rate-limit.default-permits-per-second:10}")
    private int defaultPermitsPerSecond;
    
    @Value("${rate-limit.login-permits-per-minute:5}")
    private int loginPermitsPerMinute;
    
    public boolean tryAcquireByIp(String ip) {
        String key = DEFAULT_RATE_LIMITER_KEY + ip;
        return tryAcquire(key, defaultPermitsPerSecond, 1, RateIntervalUnit.SECONDS);
    }
    
    public boolean tryAcquireLogin(String username) {
        String key = LOGIN_RATE_LIMITER_KEY + username;
        return tryAcquire(key, loginPermitsPerMinute, 1, RateIntervalUnit.MINUTES);
    }
    
    public boolean tryAcquireApi(String userId, String apiKey, int permitsPerSecond) {
        String key = API_RATE_LIMITER_KEY + userId + ":" + apiKey;
        return tryAcquire(key, permitsPerSecond, 1, RateIntervalUnit.SECONDS);
    }
    
    private boolean tryAcquire(String key, int rate, int rateInterval, RateIntervalUnit unit) {
        RRateLimiter rateLimiter = redissonClient.getRateLimiter(key);
        
        if (!rateLimiter.isExists()) {
            rateLimiter.trySetRate(RateType.OVERALL, rate, rateInterval, unit);
        }
        
        return rateLimiter.tryAcquire(1);
    }
}
