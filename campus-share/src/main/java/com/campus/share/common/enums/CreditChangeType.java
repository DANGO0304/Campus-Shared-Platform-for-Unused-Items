package com.campus.share.common.enums;

public enum CreditChangeType {
    ORDER_COMPLETED,      // 订单完成
    ORDER_RETURN_LATE,    // 逾期归还
    COMPLAINT_VALID,      // 投诉成立
    COMPLAINT_INVALID,    // 投诉不成立（不影响）
    REWARD                // 奖励
}