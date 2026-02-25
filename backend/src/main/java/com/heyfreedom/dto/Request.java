package com.heyfreedom.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class LoginRequest {
    private String code;
}

@Data
public class UserProfileRequest {
    private LocalDate birthday;
    private Integer gender;
    private Integer retirementAge;
    private String nickname;
    private String avatarUrl;
}

@Data
public class PostRequest {
    private String content;
    private String images;
    private String mood;
    private Integer isPublic;
    private Integer daysToRetirement;
}

@Data
public class FundGoalRequest {
    private Long totalAmount;
    private Long monthlyAmount;
}
