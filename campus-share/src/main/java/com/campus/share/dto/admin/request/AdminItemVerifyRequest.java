// 物品审核请求
package com.campus.share.dto.admin.request;

import lombok.Data;

@Data
public class AdminItemVerifyRequest {
    private Long itemId;
    private Boolean pass;        // true-通过，false-拒绝
    private String rejectReason; // 拒绝原因（若不通过）
}