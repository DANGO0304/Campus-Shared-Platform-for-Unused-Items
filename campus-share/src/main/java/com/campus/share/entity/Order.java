package com.campus.share.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.campus.share.common.enums.OrderStatus;
import com.campus.share.common.enums.RentalType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("`order`")  // 注意转义，order是MySQL关键字
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;

    private Long itemId;

    private Long renterId;

    private Long ownerId;

    private OrderStatus status;

    private RentalType rentalType;

    private BigDecimal unitPrice;

    private BigDecimal depositAmount;

    private Integer rentalDays;

    private BigDecimal totalAmount;

    private LocalDate startDate;

    private LocalDate endDate;

    private LocalDate actualReturnDate;

    private LocalDateTime renterConfirmTime;

    private LocalDateTime ownerConfirmTime;

    private String cancelReason;

    private LocalDateTime cancelTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}