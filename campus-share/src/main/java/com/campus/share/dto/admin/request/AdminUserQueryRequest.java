// 用户列表查询参数
package com.campus.share.dto.admin.request;

import lombok.Data;

@Data
public class AdminUserQueryRequest {
    private String keyword;      // 用户名/昵称/学号
    private Integer status;      // 1-正常，2-冻结，3-注销
    private Boolean isVerified;  // 是否实名认证
    private Integer page = 1;
    private Integer size = 10;
}