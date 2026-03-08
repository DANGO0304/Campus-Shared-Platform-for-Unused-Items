package com.campus.share.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * 举报类型
 */
public enum ComplaintType {
    FRAUD(1, "欺诈行为"),
    ITEM_MISMATCH(2, "物品与描述不符"),
    BREACH_OF_CONTRACT(3, "恶意违约"),
    HARASSMENT(4, "骚扰行为"),
    OTHER(5, "其他");

    @EnumValue
    private final int code;
    private final String desc;

    ComplaintType(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static ComplaintType fromCode(int code) {
        for (ComplaintType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        return OTHER;
    }
}