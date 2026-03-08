package com.campus.share.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum RentalType {
    DAILY(1, "按天"),
    WEEKLY(2, "按周"),
    MONTHLY(3, "按月"),
    LONG_TERM(4, "长期");

    @EnumValue  // 指定数据库存储的值
    private final int code;
    private final String description;

    RentalType(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}