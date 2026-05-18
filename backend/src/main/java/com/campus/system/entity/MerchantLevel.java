package com.campus.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("merchant_levels")
public class MerchantLevel {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String levelName;

    private Integer minScore;

    private BigDecimal discount;

    private BigDecimal feeRate;

    private String badge;

    private String description;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
