package com.campus.share.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.share.common.enums.MessageType;
import com.campus.share.dto.request.MessageSendRequest;
import com.campus.share.dto.response.ConversationResponse;
import com.campus.share.dto.response.MessageResponse;
import com.campus.share.service.MessageService;
import com.campus.share.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/messages")
@RequiredArgsConstructor
@Tag(name = "消息管理", description = "用户消息、聊天接口")
public class MessageController {
    private final MessageService messageService;
    private final UserService userService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "发送消息")
    public MessageResponse sendMessage(@Valid @RequestBody MessageSendRequest request) {
        Long senderId = userService.getCurrentUser().getId();
        return messageService.sendMessage(senderId, request);
    }

    @GetMapping
    @Operation(summary = "获取聊天记录（与特定用户或订单）")
    public Page<MessageResponse> getMessages(
            @RequestParam(required = false) Long userId,      // 对方用户ID
            @RequestParam(required = false) Long orderId,     // 关联订单ID（可选，二选一）
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Long currentUserId = userService.getCurrentUser().getId();
        if (userId == null && orderId == null) {
            throw new IllegalArgumentException("必须提供 userId 或 orderId 参数");
        }
        return messageService.getMessages(currentUserId, userId, orderId, page, size);
    }

    @GetMapping("/conversations")
    @Operation(summary = "获取当前用户的会话列表")
    public List<ConversationResponse> getConversations() {
        Long userId = userService.getCurrentUser().getId();
        return messageService.getConversations(userId);
    }

    @PutMapping("/read")
    @Operation(summary = "标记与某人的所有消息为已读")
    public void markAsRead(@RequestParam(required = true) Long otherUserId) {
        Long currentUserId = userService.getCurrentUser().getId();
        messageService.markAsRead(currentUserId, otherUserId);
    }

    @PutMapping("/{messageId}/read")
    @Operation(summary = "标记单条消息为已读")
    public void markMessageAsRead(@PathVariable Long messageId) {
        Long userId = userService.getCurrentUser().getId();
        messageService.markMessageAsRead(userId, messageId);
    }

    @GetMapping("/unread/count")
    @Operation(summary = "获取当前用户未读消息总数")
    public Integer getUnreadCount() {
        Long userId = userService.getCurrentUser().getId();
        return messageService.getUnreadCount(userId);
    }

    @GetMapping("/by-type")
    @Operation(summary = "按类型获取消息")
    public Page<MessageResponse> getMessages(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long orderId,
            @RequestParam(required = false) MessageType type,   // 新增类型过滤
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Long currentUserId = userService.getCurrentUser().getId();
        // 在服务层添加 type 查询条件
        return messageService.getMessages(currentUserId, userId, orderId, type, page, size);
    }
}