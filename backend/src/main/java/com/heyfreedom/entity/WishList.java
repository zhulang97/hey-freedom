package com.heyfreedom.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("wish_lists")
public class WishList {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    private String content;
    private Integer isCompleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
