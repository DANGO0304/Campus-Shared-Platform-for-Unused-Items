package com.campus.share.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum ConditionLevel {
    NEW(1),        // 全新
    GOOD(2),       // 良好
    FAIR(3),       // 一般
    POOR(4);       // 较差

    @EnumValue
    private final int value;

    ConditionLevel(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}