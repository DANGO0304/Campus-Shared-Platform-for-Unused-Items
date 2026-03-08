package com.campus.share.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * 举报处理状态
 */
public enum ComplaintStatus {
    PENDING(1, "待处理"),
    PROCESSING(2, "处理中"),
    HANDLED(3, "已处理"),
    REJECTED(4, "已驳回");

    @EnumValue
    private final int code;
    private final String desc;

    ComplaintStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static ComplaintStatus fromCode(int code) {
        for (ComplaintStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return PENDING;
    }
}