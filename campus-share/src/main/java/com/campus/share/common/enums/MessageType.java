package com.campus.share.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum MessageType {
    NORMAL(1),     // 普通消息
    SYSTEM(2),     // 系统通知
    ORDER(3);      // 订单提醒

    @EnumValue
    private final int value;

    MessageType(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}