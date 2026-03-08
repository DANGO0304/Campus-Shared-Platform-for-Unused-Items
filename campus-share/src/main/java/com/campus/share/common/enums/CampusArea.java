package com.campus.share.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum CampusArea {
    HIGHER("HIGHER"),     // 高要校区
    DINGHU("DINGHU");     // 鼎湖校区

    @EnumValue
    private final String value;

    CampusArea(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}