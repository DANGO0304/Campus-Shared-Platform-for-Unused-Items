package com.campus.share.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_credit")
public class UserCredit {
    @TableId
    private Long userId;

    private Integer currentScore;

    private String creditLevel;

    private Integer totalCompletedOrders;

    private Integer positiveReviews;

    private Integer neutralReviews;

    private Integer negativeReviews;

    private Integer complaintsReceived;

    private Integer lateReturns;

    private LocalDateTime lastCalculationTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}