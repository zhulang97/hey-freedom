package com.heyfreedom.controller;

import com.heyfreedom.dto.LoginRequest;
import com.heyfreedom.dto.UserProfileRequest;
import com.heyfreedom.entity.User;
import com.heyfreedom.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginRequest request) {
        User user = userService.login(request.getCode());
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("nickname", user.getNickname());
        result.put("avatarUrl", user.getAvatarUrl());
        result.put("birthday", user.getBirthday());
        result.put("gender", user.getGender());
        result.put("retirementAge", user.getRetirementAge());
        
        return result;
    }
    
    @GetMapping("/info")
    public Map<String, Object> getUserInfo(@RequestParam Long userId) {
        User user = userService.getUserInfo(userId);
        
        Map<String, Object> result = new HashMap<>();
        if (user != null) {
            result.put("id", user.getId());
            result.put("nickname", user.getNickname());
            result.put("avatarUrl", user.getAvatarUrl());
            result.put("birthday", user.getBirthday());
            result.put("gender", user.getGender());
            result.put("retirementAge", user.getRetirementAge());
        }
        
        return result;
    }
    
    @PutMapping("/profile")
    public Map<String, Object> updateProfile(@RequestParam Long userId, @RequestBody UserProfileRequest request) {
        User user = userService.updateProfile(userId, request);
        
        Map<String, Object> result = new HashMap<>();
        if (user != null) {
            result.put("id", user.getId());
            result.put("nickname", user.getNickname());
            result.put("avatarUrl", user.getAvatarUrl());
            result.put("birthday", user.getBirthday());
            result.put("gender", user.getGender());
            result.put("retirementAge", user.getRetirementAge());
        }
        
        return result;
    }
}
