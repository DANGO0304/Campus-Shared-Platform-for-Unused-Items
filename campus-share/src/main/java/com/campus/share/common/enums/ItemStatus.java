package com.campus.share.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum ItemStatus {
    AVAILABLE(1),  // 可租
    RENTING(2),    // 租借中
    OFF_SHELF(3);   // 已下架

    @EnumValue
    private final int value;

    ItemStatus(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}