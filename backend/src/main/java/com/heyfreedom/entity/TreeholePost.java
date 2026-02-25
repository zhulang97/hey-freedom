package com.heyfreedom.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("treehole_posts")
public class TreeholePost {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    private String content;
    private String images;
    private String mood;
    private Integer isPublic;
    private Integer daysToRetirement;
    private Integer likesCount;
    private Integer commentsCount;
    private Integer auditStatus;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    @TableField(exist = false)
    private String nickname;
    
    @TableField(exist = false)
    private String avatarUrl;
}
