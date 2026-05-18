package com.campus.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("wallet_records")
public class WalletRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long walletId;

    /** 1-充值 2-提现 3-支付 4-收入 5-退款 */
    private Integer type;

    private BigDecimal amount;

    private Long orderId;

    private String description;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
