package com.campus.share.common.exception;

import lombok.Getter;

@Getter
public enum ErrorCode {
    // 通用错误
    SUCCESS(200, "成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未认证"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    // 业务错误 (业务相关以 1000 开头)
    USERNAME_EXISTS(1001, "用户名已存在"),
    STUDENT_ID_EXISTS(1002, "学号已注册"),
    USER_NOT_FOUND(1003, "用户不存在"),
    PASSWORD_ERROR(1004, "密码错误"),

    ITEM_NOT_FOUND(2001, "物品不存在"),
    ITEM_NOT_EDITABLE(2002, "物品当前状态不可修改"),
    ALREADY_FAVORITED(2003, "已经收藏过该物品"),

    ORDER_NOT_FOUND(3001, "订单不存在"),
    ORDER_STATUS_INVALID(3002, "订单状态不允许此操作"),
    ORDER_CANNOT_CANCEL(3003, "当前状态不可取消"),
    ITEM_NOT_AVAILABLE(2002, "物品不可租"),
    CANNOT_RENT_OWN_ITEM(2003, "不能租借自己的物品"),
    INVALID_RENTAL_DAYS(2004, "租借天数无效"),
    RENTAL_DAYS_TOO_SHORT(2005, "租借天数少于最短要求"),
    RENTAL_DAYS_TOO_LONG(2006, "租借天数超过最长限制"),
    DEPOSIT_FREEZE_FAILED(4001, "押金冻结失败"),

    MESSAGE_NOT_FOUND(5001, "消息不存在或无权访问"),

    ACCOUNT_NOT_FOUND(4001, "账户不存在"),
    INSUFFICIENT_BALANCE(4002, "可用余额不足"),
    INSUFFICIENT_FROZEN_BALANCE(4003, "冻结余额不足"),
    ACCOUNT_UPDATE_FAILED(4004, "账户更新失败，请重试"),
    PAY_PASSWORD_NOT_SET(4005, "支付密码未设置"),
    PAY_PASSWORD_ALREADY_SET(4006, "支付密码已设置"),
    PAY_PASSWORD_ERROR(4007, "支付密码错误"),

    COMPLAINT_NOT_FOUND(6001, "举报不存在"),
    CANNOT_OPERATE_SELF(6002, "不能操作自己的账户"),

    AUTH_NOT_FOUND(7001, "认证不存在"),
    AUTH_ALREADY_HANDLED(7002, "认证不存在"),
    ALREADY_REAL_NAME_VERIFIED(7003, "已实名"),
    AUTH_ALREADY_SUBMITTED(7004, "待审核"),

    CANNOT_REPORT_SELF(8001, "无法举报自己"),
    COMPLAINT_ALREADY_EXISTS(8001, "举报已存在"),
    COMPLAINT_ALREADY_HANDLED(8003, "举报已处理"),
    PUNISHMENT_DETAILS_REQUIRED(8004, "需要惩罚情况"),

    ORDER_NOT_COMPLETED(3004, "订单不存在"),
    ALREADY_EVALUATED(3005, "订单不存在"),
    ITEM_HAS_ONGOING_ORDER(3006, "订单不存在"),
    OLD_PASSWORD_ERROR(1005, "密码错误"),
    LOGIN_FAILED(1006, "登录失败"),
    FILE_UPLOAD_FAILED(1007, "图片上传失败"),
    REJECT_REASON_REQUIRED(1008, "空")
    ;


    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}