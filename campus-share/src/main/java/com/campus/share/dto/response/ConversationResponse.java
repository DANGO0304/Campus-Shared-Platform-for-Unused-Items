package com.campus.share.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ConversationResponse {
    private Long otherUserId;           // 对方用户ID
    private String otherUserNickname;
    private String otherUserAvatar;
    private String lastMessageContent;   // 最后一条消息内容
    private LocalDateTime lastMessageTime;
    private Integer unreadCount;         // 未读消息数
    private Long relatedOrderId;         // 可能关联的订单ID（如果最后一条消息关联订单）
}