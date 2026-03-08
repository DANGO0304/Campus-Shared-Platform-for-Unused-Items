package com.campus.share.dto.request;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
public class ChangePayPasswordRequest {
    @NotBlank(message = "旧支付密码不能为空")
    private String oldPassword;
    
    @NotBlank(message = "新支付密码不能为空")
    @Size(min = 6, message = "新支付密码长度至少6位")
    private String newPassword;
}