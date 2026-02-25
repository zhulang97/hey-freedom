package com.heyfreedom.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.heyfreedom.dto.UserProfileRequest;
import com.heyfreedom.entity.User;
import com.heyfreedom.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserMapper userMapper;
    
    @Value("${hey-freedom.wechat.app-id:}")
    private String appId;
    
    @Value("${hey-freedom.wechat.app-secret:}")
    private String appSecret;
    
    private final RestTemplate restTemplate = new RestTemplate();
    
    public User login(String code) {
        if (appId.isEmpty() || appSecret.isEmpty()) {
            log.warn("微信AppID或AppSecret未配置");
            return getDefaultUser();
        }
        
        try {
            String url = String.format(
                "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                appId, appSecret, code
            );
            
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            if (response == null) {
                return getDefaultUser();
            }
            
            String openid = (String) response.get("openid");
            if (openid == null) {
                return getDefaultUser();
            }
            
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getOpenid, openid);
            User user = userMapper.selectOne(wrapper);
            
            if (user == null) {
                user = new User();
                user.setOpenid(openid);
                user.setNickname("打工人");
                user.setRetirementAge(60);
                userMapper.insert(user);
            }
            
            return user;
        } catch (Exception e) {
            log.error("微信登录失败", e);
            return getDefaultUser();
        }
    }
    
    public User getUserInfo(Long userId) {
        return userMapper.selectById(userId);
    }
    
    public User updateProfile(Long userId, UserProfileRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return null;
        }
        
        if (request.getBirthday() != null) {
            user.setBirthday(request.getBirthday());
        }
        if (request.getGender() != null) {
            user.setGender(request.getGender());
        }
        if (request.getRetirementAge() != null) {
            user.setRetirementAge(request.getRetirementAge());
        }
        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getAvatarUrl() != null) {
            user.setAvatarUrl(request.getAvatarUrl());
        }
        
        userMapper.updateById(user);
        return user;
    }
    
    private User getDefaultUser() {
        User user = new User();
        user.setId(1L);
        user.setNickname("打工人");
        user.setRetirementAge(60);
        return user;
    }
}
