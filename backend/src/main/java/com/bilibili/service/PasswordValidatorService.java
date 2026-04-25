package com.bilibili.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PasswordValidatorService {
    
    @Value("${password.min-length:8}")
    private int minLength;
    
    @Value("${password.require-uppercase:true}")
    private boolean requireUppercase;
    
    @Value("${password.require-lowercase:true}")
    private boolean requireLowercase;
    
    @Value("${password.require-digit:true}")
    private boolean requireDigit;
    
    @Value("${password.require-special:false}")
    private boolean requireSpecial;
    
    public void validate(String password) {
        List<String> errors = new ArrayList<>();
        
        if (password == null || password.length() < minLength) {
            errors.add("密码最少需要 " + minLength + " 位");
        }
        
        if (requireUppercase && !password.matches(".*[A-Z].*")) {
            errors.add("密码需要包含大写字母");
        }
        
        if (requireLowercase && !password.matches(".*[a-z].*")) {
            errors.add("密码需要包含小写字母");
        }
        
        if (requireDigit && !password.matches(".*\\d.*")) {
            errors.add("密码需要包含数字");
        }
        
        if (requireSpecial && !password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) {
            errors.add("密码需要包含特殊字符");
        }
        
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join("；", errors));
        }
    }
    
    public List<String> getRequirements() {
        List<String> requirements = new ArrayList<>();
        requirements.add("最少 " + minLength + " 位");
        if (requireUppercase) requirements.add("包含大写字母");
        if (requireLowercase) requirements.add("包含小写字母");
        if (requireDigit) requirements.add("包含数字");
        if (requireSpecial) requirements.add("包含特殊字符");
        return requirements;
    }
}
