package com.campus.share.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "提现请求")
public class WithdrawRequest {
    @NotNull(message = "提现金额不能为空")
    @Positive(message = "提现金额必须为正数")
    @Schema(description = "提现金额", example = "50.00")
    private BigDecimal amount;

    @Schema(description = "备注", example = "提现到支付宝")
    private String notes;
    
    @NotNull(message = "支付密码不能为空")
    @Schema(description = "支付密码", example = "123456")
    private String payPassword;
}