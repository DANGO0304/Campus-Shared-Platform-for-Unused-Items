package com.campus.share.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "充值请求")
public class RechargeRequest {
    @NotNull(message = "充值金额不能为空")
    @Positive(message = "充值金额必须为正数")
    @Schema(description = "充值金额", example = "100.00")
    private BigDecimal amount;
}