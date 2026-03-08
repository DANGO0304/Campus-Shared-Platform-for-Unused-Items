package com.campus.share.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum PaymentStatus {
    PENDING(1),    // 待处理
    SUCCESS(2),    // 成功
    FAILED(3);     // 失败

    @EnumValue
    private final int value;

    PaymentStatus(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}