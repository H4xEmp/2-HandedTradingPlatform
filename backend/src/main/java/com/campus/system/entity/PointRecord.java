package com.campus.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("point_records")
public class PointRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    /** 1-购物奖励 2-签到 3-评价奖励 4-消费抵扣 */
    private Integer type;

    private Integer points;

    private String description;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
