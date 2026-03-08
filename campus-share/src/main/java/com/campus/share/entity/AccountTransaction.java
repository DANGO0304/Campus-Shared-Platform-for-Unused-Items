package com.campus.share.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.campus.share.common.enums.TransactionStatus;
import com.campus.share.common.enums.TransactionType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("account_transaction")
public class AccountTransaction {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String transactionNo;       // 交易流水号

    private Long userId;                // 用户ID

    private TransactionType type;       // 交易类型

    private BigDecimal amount;           // 交易金额

    private BigDecimal beforeBalance;    // 交易前可用余额

    private BigDecimal afterBalance;     // 交易后可用余额

    private BigDecimal beforeFrozen;     // 交易前冻结余额

    private BigDecimal afterFrozen;      // 交易后冻结余额

    private Long relatedOrderId;         // 关联订单ID（可选）

    private Long relatedUserId;          // 关联用户ID（对方，如收款方）

    private TransactionStatus status;    // 交易状态

    private String notes;                 // 备注

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    private LocalDateTime completeTime;
}