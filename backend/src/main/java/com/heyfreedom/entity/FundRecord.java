package com.heyfreedom.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("fund_records")
public class FundRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    private BigDecimal amount;
    private String note;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
