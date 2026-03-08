package com.campus.share.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.campus.share.common.enums.PaymentStatus;
import com.campus.share.common.enums.PaymentType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("order_payment")
public class OrderPayment {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private PaymentType paymentType;

    private BigDecimal amount;

    private Long payerId;

    private Long payeeId;

    private String transactionNo;

    private PaymentStatus paymentStatus;

    private String notes;

    private LocalDateTime createTime;

    private LocalDateTime completeTime;
}