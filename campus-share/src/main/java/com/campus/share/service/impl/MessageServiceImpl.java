package com.campus.share.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.share.common.enums.MessageType;
import com.campus.share.common.exception.BusinessException;
import com.campus.share.common.exception.ErrorCode;
import com.campus.share.dto.request.MessageSendRequest;
import com.campus.share.dto.response.ConversationResponse;
import com.campus.share.dto.response.MessageResponse;
import com.campus.share.dto.response.UserSimpleResponse;
import com.campus.share.entity.Message;
import com.campus.share.mapper.MessageMapper;
import com.campus.share.mapper.OrderMapper;
import com.campus.share.service.MessageService;
import com.campus.share.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {
    private final MessageMapper messageMapper;
    private final UserService userService;
    private final OrderMapper orderMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MessageResponse sendMessage(Long senderId, MessageSendRequest request) {
        try {
            log.info("用户发送消息，发送者ID: {}, 接收者ID: {}, 消息类型: {}", senderId, request.getReceiverId(), request.getMessageType());
            
            // 校验参数
            if (request.getReceiverId() == null) {
                log.warn("接收者ID为空，发送者ID: {}", senderId);
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request.getContent() == null || request.getContent().trim().isEmpty()) {
                log.warn("消息内容为空，发送者ID: {}", senderId);
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            // 校验接收者存在
            try {
                userService.getUserDetail(request.getReceiverId());
            } catch (Exception e) {
                log.warn("接收者不存在，接收者ID: {}", request.getReceiverId());
                throw new BusinessException(ErrorCode.USER_NOT_FOUND);
            }

            // 校验订单存在（如果提供了订单ID）
            if (request.getRelatedOrderId() != null) {
                if (orderMapper.selectById(request.getRelatedOrderId()) == null) {
                    log.warn("订单不存在，订单ID: {}", request.getRelatedOrderId());
                    throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
                }
            }

            Message message = new Message();
            message.setSenderId(senderId);
            message.setReceiverId(request.getReceiverId());
            message.setContent(request.getContent());
            message.setMessageType(request.getMessageType());
            message.setRelatedOrderId(request.getRelatedOrderId());
            message.setIsRead(false);
            message.setSendTime(LocalDateTime.now());
            messageMapper.insert(message);
            log.info("消息发送成功，消息ID: {}", message.getId());

            return convertToResponse(message);
        } catch (BusinessException e) {
            log.error("发送消息失败，发送者ID: {}", senderId, e);
            throw e;
        } catch (Exception e) {
            log.error("发送消息时发生系统错误，发送者ID: {}", senderId, e);
            throw new RuntimeException("发送消息失败", e);
        }
    }

    @Override
    public Page<MessageResponse> getMessages(Long currentUserId, Long otherUserId, Long orderId, Integer page, Integer size) {
        try {
            log.info("获取消息列表，用户ID: {}, 对方用户ID: {}, 订单ID: {}, 页码: {}, 每页大小: {}", currentUserId, otherUserId, orderId, page, size);
            
            // 校验参数
            if (currentUserId == null) {
                log.warn("当前用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (page == null || page < 1) {
                page = 1;
            }
            if (size == null || size < 1 || size > 100) {
                size = 20;
            }
            
            LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
            // 只查询当前用户参与的消息（作为发送者或接收者）
            if (orderId != null) {
                // 按订单过滤
                wrapper.eq(Message::getRelatedOrderId, orderId);
                // 并且当前用户必须是参与者
                wrapper.and(w -> w.eq(Message::getSenderId, currentUserId)
                        .or().eq(Message::getReceiverId, currentUserId));
            } else if (otherUserId != null) {
                // 与特定用户的聊天记录
                wrapper.and(w -> w.and(w2 -> w2.eq(Message::getSenderId, currentUserId)
                                .eq(Message::getReceiverId, otherUserId))
                        .or(w3 -> w3.eq(Message::getSenderId, otherUserId)
                                .eq(Message::getReceiverId, currentUserId)));
            } else {
                // 不应该出现，但防止空查询
                log.warn("获取消息列表参数错误，用户ID: {}", currentUserId);
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            wrapper.orderByDesc(Message::getSendTime);

            Page<Message> messagePage = messageMapper.selectPage(new Page<>(page, size), wrapper);
            log.info("查询到 {} 条消息", messagePage.getTotal());
            
            // 批量转换消息为响应DTO，减少数据库查询次数
            List<MessageResponse> records = batchConvertToResponse(messagePage.getRecords());

            Page<MessageResponse> result = new Page<>(messagePage.getCurrent(), messagePage.getSize(), messagePage.getTotal());
            result.setRecords(records);
            log.info("消息列表构建完成，返回 {} 条记录", records.size());
            return result;
        } catch (BusinessException e) {
            log.error("获取消息列表失败，用户ID: {}", currentUserId, e);
            throw e;
        } catch (Exception e) {
            log.error("获取消息列表时发生系统错误，用户ID: {}", currentUserId, e);
            throw new RuntimeException("获取消息列表失败", e);
        }
    }

    @Override
    public List<ConversationResponse> getConversations(Long userId) {
        try {
            log.info("获取用户会话列表，用户ID: {}", userId);
            
            // 校验参数
            if (userId == null) {
                log.warn("用户ID为空");
                return new ArrayList<>();
            }
            
            // 查询当前用户参与的所有消息，按对方用户分组，获取每个会话的最新消息和未读数
            List<Message> messages = messageMapper.selectList(new LambdaQueryWrapper<Message>()
                    .eq(Message::getSenderId, userId)
                    .or()
                    .eq(Message::getReceiverId, userId)
                    .orderByDesc(Message::getSendTime));
            log.info("查询到 {} 条消息", messages.size());

            if (messages == null || messages.isEmpty()) {
                log.info("没有找到消息，返回空列表");
                return new ArrayList<>();
            }

            // 使用Map分组，key为对方用户ID
            // 对于系统消息，将其归为系统用户会话
            Map<Long, List<Message>> groupedByOther = messages.stream()
                    .collect(Collectors.groupingBy(msg -> {
                        if (msg.getSenderId().equals(userId)) {
                            return msg.getReceiverId();
                        } else {
                            // 系统消息（发送者ID为1）
                            if (msg.getSenderId() == 1L) {
                                return 1L; // 系统用户ID
                            }
                            return msg.getSenderId();
                        }
                    }));
            log.info("分组后有 {} 个会话", groupedByOther.size());

            // 批量获取用户信息，减少数据库查询次数
            List<Long> userIds = new ArrayList<>(groupedByOther.keySet());
            Map<Long, UserSimpleResponse> userMap = new java.util.HashMap<>();
            for (Long otherUserId : userIds) {
                try {
                    UserSimpleResponse user = getUserSimple(otherUserId);
                    userMap.put(otherUserId, user);
                } catch (Exception e) {
                    log.error("获取用户信息失败，用户ID: {}", otherUserId, e);
                }
            }

            List<ConversationResponse> conversations = new ArrayList<>();
            for (Map.Entry<Long, List<Message>> entry : groupedByOther.entrySet()) {
                Long otherUserId = entry.getKey();
                List<Message> msgs = entry.getValue();
                // 最新消息
                Message lastMsg = msgs.stream()
                        .max(Comparator.comparing(Message::getSendTime))
                        .orElse(null);
                if (lastMsg == null) {
                    continue;
                }

                // 未读计数：对方发送给我的且未读的消息数量
                long unread = msgs.stream()
                        .filter(msg -> msg.getReceiverId().equals(userId) && !msg.getIsRead())
                        .count();

                // 获取对方用户信息
                UserSimpleResponse otherUser = userMap.get(otherUserId);
                if (otherUser == null) {
                    continue;
                }

                conversations.add(ConversationResponse.builder()
                        .otherUserId(otherUserId)
                        .otherUserNickname(otherUser.getNickname())
                        .otherUserAvatar(otherUser.getAvatarUrl())
                        .lastMessageContent(lastMsg.getContent())
                        .lastMessageTime(lastMsg.getSendTime())
                        .unreadCount((int) unread)
                        .relatedOrderId(lastMsg.getRelatedOrderId())
                        .build());
            }

            // 按最后消息时间倒序排序
            conversations.sort((a, b) -> b.getLastMessageTime().compareTo(a.getLastMessageTime()));
            log.info("会话列表构建完成，返回 {} 个会话", conversations.size());
            return conversations;
        } catch (Exception e) {
            log.error("获取会话列表失败，用户ID: {}", userId, e);
            throw new RuntimeException("获取会话列表失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long userId, Long otherUserId) {
        try {
            log.info("标记消息为已读，用户ID: {}, 对方用户ID: {}", userId, otherUserId);
            
            // 校验参数
            if (userId == null || otherUserId == null) {
                log.warn("用户ID或对方用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            messageMapper.markAsRead(userId, otherUserId);
            log.info("消息标记为已读成功");
        } catch (BusinessException e) {
            log.error("标记消息为已读失败，用户ID: {}, 对方用户ID: {}", userId, otherUserId, e);
            throw e;
        } catch (Exception e) {
            log.error("标记消息为已读时发生系统错误，用户ID: {}, 对方用户ID: {}", userId, otherUserId, e);
            throw new RuntimeException("标记消息为已读失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markMessageAsRead(Long userId, Long messageId) {
        try {
            log.info("标记单条消息为已读，用户ID: {}, 消息ID: {}", userId, messageId);
            
            // 校验参数
            if (userId == null || messageId == null) {
                log.warn("用户ID或消息ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            int updated = messageMapper.markMessageAsRead(messageId, userId);
            if (updated == 0) {
                log.warn("消息不存在或无权限，用户ID: {}, 消息ID: {}", userId, messageId);
                throw new BusinessException(ErrorCode.MESSAGE_NOT_FOUND);
            }
            log.info("消息标记为已读成功，消息ID: {}", messageId);
        } catch (BusinessException e) {
            log.error("标记消息为已读失败，用户ID: {}, 消息ID: {}", userId, messageId, e);
            throw e;
        } catch (Exception e) {
            log.error("标记消息为已读时发生系统错误，用户ID: {}, 消息ID: {}", userId, messageId, e);
            throw new RuntimeException("标记消息为已读失败", e);
        }
    }

    @Override
    public int getUnreadCount(Long userId) {
        try {
            log.info("获取未读消息数量，用户ID: {}", userId);
            
            // 校验参数
            if (userId == null) {
                log.warn("用户ID为空");
                return 0;
            }
            
            int count = messageMapper.selectCount(new LambdaQueryWrapper<Message>()
                    .eq(Message::getReceiverId, userId)
                    .eq(Message::getIsRead, false)).intValue();
            log.info("未读消息数量: {}", count);
            return count;
        } catch (Exception e) {
            log.error("获取未读消息数量失败，用户ID: {}", userId, e);
            throw new RuntimeException("获取未读消息数量失败", e);
        }
    }

    @Override
    public void sendSystemMessage(Long receiverId, String content, Long relatedOrderId) {
        try {
            log.info("发送系统消息，接收者ID: {}, 相关订单ID: {}", receiverId, relatedOrderId);
            
            // 校验参数
            if (receiverId == null) {
                log.warn("接收者ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (content == null || content.trim().isEmpty()) {
                log.warn("消息内容为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            // 检查接收者是否存在
            try {
                userService.getUserDetail(receiverId);
            } catch (Exception e) {
                log.warn("接收者不存在，接收者ID: {}", receiverId);
                throw new BusinessException(ErrorCode.USER_NOT_FOUND);
            }
            
            // 校验订单存在（如果提供了订单ID）
            if (relatedOrderId != null) {
                if (orderMapper.selectById(relatedOrderId) == null) {
                    log.warn("订单不存在，订单ID: {}", relatedOrderId);
                    throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
                }
            }
            
            Message message = new Message();
            message.setSenderId(1L); // 使用用户ID为1的用户作为系统消息发送者
            message.setReceiverId(receiverId);
            message.setContent(content);
            message.setMessageType(MessageType.SYSTEM);
            message.setRelatedOrderId(relatedOrderId);
            message.setIsRead(false);
            message.setSendTime(LocalDateTime.now());
            messageMapper.insert(message);
            log.info("系统消息发送成功，消息ID: {}", message.getId());
        } catch (BusinessException e) {
            log.error("发送系统消息失败，接收者ID: {}", receiverId, e);
            throw e;
        } catch (Exception e) {
            log.error("发送系统消息时发生系统错误，接收者ID: {}", receiverId, e);
            throw new RuntimeException("发送系统消息失败", e);
        }
    }

    @Override
    public Page<MessageResponse> getMessages(Long currentUserId, Long userId, Long orderId, MessageType type, Integer page, Integer size) {
        try {
            log.info("获取消息列表，用户ID: {}, 对方用户ID: {}, 订单ID: {}, 消息类型: {}, 页码: {}, 每页大小: {}", currentUserId, userId, orderId, type, page, size);
            
            // 校验参数
            if (currentUserId == null) {
                log.warn("当前用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (page == null || page < 1) {
                page = 1;
            }
            if (size == null || size < 1 || size > 100) {
                size = 20;
            }
            
            LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
            // 只查询当前用户参与的消息（作为发送者或接收者）
            if (orderId != null) {
                // 按订单过滤
                wrapper.eq(Message::getRelatedOrderId, orderId);
                // 并且当前用户必须是参与者
                wrapper.and(w -> w.eq(Message::getSenderId, currentUserId)
                        .or().eq(Message::getReceiverId, currentUserId));
            } else if (userId != null) {
                // 与特定用户的聊天记录
                wrapper.and(w -> w.and(w2 -> w2.eq(Message::getSenderId, currentUserId)
                                .eq(Message::getReceiverId, userId))
                        .or(w3 -> w3.eq(Message::getSenderId, userId)
                                .eq(Message::getReceiverId, currentUserId)));
            } else {
                // 不应该出现，但防止空查询
                log.warn("获取消息列表参数错误，用户ID: {}", currentUserId);
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            // 按消息类型过滤
            if (type != null) {
                wrapper.eq(Message::getMessageType, type);
            }
            wrapper.orderByDesc(Message::getSendTime);

            Page<Message> messagePage = messageMapper.selectPage(new Page<>(page, size), wrapper);
            log.info("查询到 {} 条消息", messagePage.getTotal());
            
            // 批量转换消息为响应DTO，减少数据库查询次数
            List<MessageResponse> records = batchConvertToResponse(messagePage.getRecords());

            Page<MessageResponse> result = new Page<>(messagePage.getCurrent(), messagePage.getSize(), messagePage.getTotal());
            result.setRecords(records);
            log.info("消息列表构建完成，返回 {} 条记录", records.size());
            return result;
        } catch (BusinessException e) {
            log.error("获取消息列表失败，用户ID: {}", currentUserId, e);
            throw e;
        } catch (Exception e) {
            log.error("获取消息列表时发生系统错误，用户ID: {}", currentUserId, e);
            throw new RuntimeException("获取消息列表失败", e);
        }
    }

    // 辅助方法
    private MessageResponse convertToResponse(Message message) {
        try {
            UserSimpleResponse sender = getUserSimple(message.getSenderId());
            UserSimpleResponse receiver = getUserSimple(message.getReceiverId());

            return MessageResponse.builder()
                    .id(message.getId())
                    .senderId(message.getSenderId())
                    .senderNickname(sender.getNickname())
                    .senderAvatar(sender.getAvatarUrl())
                    .receiverId(message.getReceiverId())
                    .receiverNickname(receiver.getNickname())
                    .receiverAvatar(receiver.getAvatarUrl())
                    .content(message.getContent())
                    .messageType(message.getMessageType())
                    .relatedOrderId(message.getRelatedOrderId())
                    .isRead(message.getIsRead())
                    .readTime(message.getReadTime())
                    .sendTime(message.getSendTime())
                    .build();
        } catch (Exception e) {
            log.error("消息转换失败，消息ID: {}", message.getId(), e);
            throw new RuntimeException("消息转换失败", e);
        }
    }

    // 批量转换消息为MessageResponse，减少数据库查询次数
    private List<MessageResponse> batchConvertToResponse(List<Message> messages) {
        try {
            if (messages == null || messages.isEmpty()) {
                return java.util.Collections.emptyList();
            }
            
            // 批量获取用户ID
            java.util.Set<Long> userIds = new java.util.HashSet<>();
            for (Message message : messages) {
                userIds.add(message.getSenderId());
                userIds.add(message.getReceiverId());
            }
            
            // 批量查询用户信息
            Map<Long, UserSimpleResponse> userMap = new java.util.HashMap<>();
            for (Long userId : userIds) {
                try {
                    UserSimpleResponse user = getUserSimple(userId);
                    userMap.put(userId, user);
                } catch (Exception e) {
                    log.error("获取用户信息失败，用户ID: {}", userId, e);
                }
            }
            
            // 构建响应
            return messages.stream().map(message -> {
                UserSimpleResponse sender = userMap.get(message.getSenderId());
                UserSimpleResponse receiver = userMap.get(message.getReceiverId());
                
                if (sender == null || receiver == null) {
                    log.warn("消息转换失败，缺少用户信息，消息ID: {}", message.getId());
                    return null;
                }
                
                return MessageResponse.builder()
                        .id(message.getId())
                        .senderId(message.getSenderId())
                        .senderNickname(sender.getNickname())
                        .senderAvatar(sender.getAvatarUrl())
                        .receiverId(message.getReceiverId())
                        .receiverNickname(receiver.getNickname())
                        .receiverAvatar(receiver.getAvatarUrl())
                        .content(message.getContent())
                        .messageType(message.getMessageType())
                        .relatedOrderId(message.getRelatedOrderId())
                        .isRead(message.getIsRead())
                        .readTime(message.getReadTime())
                        .sendTime(message.getSendTime())
                        .build();
            }).filter(java.util.Objects::nonNull).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("批量转换消息失败", e);
            throw new RuntimeException("批量转换消息失败", e);
        }
    }

    private UserSimpleResponse getUserSimple(Long userId) {
        try {
            // 处理系统用户ID（null或0）
            if (userId == null || userId == 0L) {
                return UserSimpleResponse.builder()
                        .id(0L)
                        .nickname("系统")
                        .avatarUrl(null)
                        .creditLevel(null)
                        .build();
            }
            var userDetail = userService.getUserDetail(userId);
            return UserSimpleResponse.builder()
                    .id(userId)
                    .nickname(userDetail.getNickname())
                    .avatarUrl(userDetail.getAvatarUrl())
                    .creditLevel(userDetail.getCreditScore() != null ? userDetail.getCreditScore().getCreditLevel() : null)
                    .build();
        } catch (Exception e) {
            log.error("获取用户简单信息失败，用户ID: {}", userId, e);
            throw new RuntimeException("获取用户简单信息失败", e);
        }
    }
}