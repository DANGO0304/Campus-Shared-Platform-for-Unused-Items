package com.campus.share.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum TransactionStatus {
    PENDING(1),    // 处理中
    SUCCESS(2),    // 成功
    FAILED(3);     // 失败

    @EnumValue
    private final int value;

    TransactionStatus(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
