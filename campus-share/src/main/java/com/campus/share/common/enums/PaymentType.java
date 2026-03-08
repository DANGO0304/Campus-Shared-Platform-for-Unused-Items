package com.campus.share.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum PaymentType {
    DEPOSIT_FREEZE(1),    // 押金冻结
    RENTAL_PAYMENT(2),     // 租金支付
    DEPOSIT_RELEASE(3),    // 押金解冻
    COMPENSATION(4),       // 赔偿扣除
    REFUND(5);              // 退款

    @EnumValue
    private final int value;

    PaymentType(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}