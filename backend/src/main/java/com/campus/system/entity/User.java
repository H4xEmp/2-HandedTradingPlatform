package com.campus.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("users")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    private String password;

    private String nickname;

    private String avatar;

    private String phone;

    private String email;

    /** 0-普通用户 1-商家 2-管理员 */
    private Integer role;

    /** 0-禁用 1-正常 2-待审核 */
    private Integer status;

    private String name;

    private String city;

    /** 0-未知 1-男 2-女 */
    private Integer gender;

    private String bankAccount;

    private String studentId;

    private String school;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
