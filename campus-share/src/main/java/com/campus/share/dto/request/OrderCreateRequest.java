package com.campus.share.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "创建订单请求")
public class OrderCreateRequest {
    @NotNull(message = "物品ID不能为空")
    @Schema(description = "物品ID", example = "1")
    private Long itemId;

    @NotNull(message = "开始日期不能为空")
    @FutureOrPresent(message = "开始日期不能早于今天")
    @Schema(description = "租借开始日期", example = "2024-03-15")
    private LocalDate startDate;

    @NotNull(message = "结束日期不能为空")
    @Future(message = "结束日期必须晚于今天")
    @Schema(description = "租借结束日期", example = "2024-03-20")
    private LocalDate endDate;

    @Schema(description = "给物主的留言", example = "希望可以当面交易")
    private String message;
}