package com.campus.share.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * 处罚类型（管理员处理举报时使用）
 */
public enum PunishmentType {
    WARNING(1, "警告"),
    DEDUCTION(2, "信用分扣除"),
    FREEZE(3, "账户冻结"),
    BAN(4, "永久封禁");

    @EnumValue
    private final int code;
    private final String desc;

    PunishmentType(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}