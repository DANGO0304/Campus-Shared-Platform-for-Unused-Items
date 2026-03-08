package com.campus.share.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum TransactionType {
    RECHARGE(1),           // 充值
    WITHDRAW(2),           // 提现
    RENTAL_PAYMENT(3),     // 租金支付
    DEPOSIT_FREEZE(4),     // 押金冻结
    DEPOSIT_UNFREEZE(5),   // 押金解冻
    COMPENSATION(6),       // 赔偿扣除
    REFUND(7);              // 退款

    @EnumValue
    private final int value;

    TransactionType(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}