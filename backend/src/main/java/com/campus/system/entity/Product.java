package com.campus.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("products")
public class Product {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long sellerId;

    private String title;

    private String description;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private String category;

    private String images;

    /** 成色 1-10 */
    private Integer quality;

    private String conditionLevel;

    private String size;

    private String usageInstructions;

    private Integer negotiable;

    private Integer stock;

    /** 0-下架 1-在售 2-已售罄 3-待审核 */
    private Integer status;

    private Integer viewCount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String sellerName;

    @TableField(exist = false)
    private Integer totalSales;
}
