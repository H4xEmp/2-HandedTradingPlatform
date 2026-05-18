package com.campus.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("merchants")
public class Merchant {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long levelId;

    private Integer totalSales;

    private BigDecimal rating;

    private String realName;

    /** 1-男 2-女 */
    private Integer gender;

    private String phone;

    private String bankAccount;

    private String businessLicense;

    private String idCardImage;

    /** 0-待审核 1-已通过 2-已拒绝 */
    private Integer auditStatus;

    private String auditRemark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
