// 冻结/解冻用户请求
package com.campus.share.dto.admin.request;

import lombok.Data;

@Data
public class AdminUserStatusRequest {
    private Long userId;
    private Integer status;      // 2-冻结，1-正常
    private String reason;       // 操作原因
}