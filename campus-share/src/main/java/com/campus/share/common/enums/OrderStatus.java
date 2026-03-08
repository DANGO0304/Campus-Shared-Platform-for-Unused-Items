package com.campus.share.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum OrderStatus {
    PENDING_CONFIRMATION(1), // 待确认（租借方发起，等待物主确认）
    CONFIRMED(2),            // 已确认（物主确认，押金已冻结，等待租借方取货）
    IN_PROGRESS(3),          // 租借中（租借方已取货）
    AWAITING_RETURN(4),      // 待归还（租借期结束，等待物主确认归还）
    COMPLETED(5),            // 已完成（押金已处理，订单结束）
    CANCELLED(6),            // 已取消（押金已解冻）
    DISPUTED(7);              // 纠纷中（用户发起投诉）

    @EnumValue
    private final int value;

    OrderStatus(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}