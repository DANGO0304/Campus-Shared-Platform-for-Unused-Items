package com.campus.share.dto.request;

import com.campus.share.common.enums.MessageType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "发送消息请求")
public class MessageSendRequest {
    @NotNull(message = "接收者ID不能为空")
    @Schema(description = "接收者用户ID", example = "2")
    private Long receiverId;

    @NotBlank(message = "消息内容不能为空")
    @Schema(description = "消息内容", example = "你好，请问物品还在吗？")
    private String content;

    @Schema(description = "消息类型，默认NORMAL", example = "NORMAL")
    private MessageType messageType = MessageType.NORMAL;

    @Schema(description = "关联订单ID（可选）", example = "1")
    private Long relatedOrderId;
}