package com.campus.share.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.campus.share.common.enums.MessageType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("message")
public class Message {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long senderId;  // 系统消息可为空

    private Long receiverId;

    private String content;

    private MessageType messageType;

    private Long relatedOrderId;  // 关联订单ID，可选

    private Boolean isRead;

    private LocalDateTime readTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime sendTime;
}