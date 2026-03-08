package com.campus.share.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("user_account")
public class UserAccount {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private BigDecimal availableBalance;   // 可用余额

    private BigDecimal frozenBalance;      // 冻结余额（押金等）

    private BigDecimal totalRecharge;      // 累计充值

    private BigDecimal totalWithdraw;      // 累计提现

    private String payPassword;             // 支付密码（可选，简化版可不实现）

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @Version  // 乐观锁版本号，用于并发控制
    private Integer version;
}