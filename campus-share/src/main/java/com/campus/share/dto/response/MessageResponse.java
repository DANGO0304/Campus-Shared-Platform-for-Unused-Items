package com.campus.share.dto.response;

import com.campus.share.common.enums.MessageType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class MessageResponse {
    private Long id;
    private Long senderId;
    private String senderNickname;
    private String senderAvatar;
    private Long receiverId;
    private String receiverNickname;
    private String receiverAvatar;
    private String content;
    private MessageType messageType;
    private Long relatedOrderId;
    private Boolean isRead;
    private LocalDateTime readTime;
    private LocalDateTime sendTime;
}