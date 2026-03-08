package com.campus.share.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "取消订单请求")
public class OrderCancelRequest {
    @NotBlank(message = "取消原因不能为空")
    @Schema(description = "取消原因", example = "临时有事")
    private String reason;
}