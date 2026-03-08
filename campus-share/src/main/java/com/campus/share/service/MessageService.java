package com.campus.share.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.share.common.enums.MessageType;
import com.campus.share.dto.request.MessageSendRequest;
import com.campus.share.dto.response.ConversationResponse;
import com.campus.share.dto.response.MessageResponse;

import java.util.List;

public interface MessageService {
    MessageResponse sendMessage(Long senderId, MessageSendRequest request);
    Page<MessageResponse> getMessages(Long currentUserId, Long otherUserId, Long orderId, Integer page, Integer size);
    List<ConversationResponse> getConversations(Long userId);
    void markAsRead(Long userId, Long otherUserId);
    void markMessageAsRead(Long userId, Long messageId);
    int getUnreadCount(Long userId);
    void sendSystemMessage(Long receiverId, String content, Long relatedOrderId);
    Page<MessageResponse> getMessages(Long currentUserId, Long userId, Long orderId, MessageType type, Integer page, Integer size);
}