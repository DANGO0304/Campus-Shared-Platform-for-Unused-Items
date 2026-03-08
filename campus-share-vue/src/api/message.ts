import apiService from './request'
import type { PageResponse } from './item'

export interface MessageSendRequest {
  receiverId: number
  content: string
  messageType?: 'NORMAL' | 'SYSTEM' | 'ORDER'
  relatedOrderId?: number
}

export interface MessageResponse {
  id: number
  senderId: number
  senderNickname: string
  senderAvatar?: string
  receiverId: number
  receiverNickname: string
  receiverAvatar?: string
  content: string
  messageType: string
  relatedOrderId?: number
  isRead: boolean
  readTime?: string
  sendTime: string
}

export interface ConversationResponse {
  otherUserId: number
  otherUserNickname: string
  otherUserAvatar?: string
  lastMessageContent: string
  lastMessageTime: string
  unreadCount: number
  relatedOrderId?: number
}

export const sendMessage = (data: MessageSendRequest) => {
  return apiService.post<MessageResponse>('/messages', data)
}

export const getMessages = (params: {
  userId?: number
  orderId?: number
  page?: number
  size?: number
}) => {
  return apiService.get<PageResponse<MessageResponse>>('/messages', params)
}

export const getMessagesByType = (params: {
  userId?: number
  orderId?: number
  type?: string
  page?: number
  size?: number
}) => {
  return apiService.get<PageResponse<MessageResponse>>('/messages/by-type', params)
}

export const getConversations = () => {
  return apiService.get<ConversationResponse[]>('/messages/conversations')
}

export const markAsRead = (otherUserId?: number) => {
  return apiService.put<void>('/messages/read', null, {
    params: { otherUserId }
  })
}

export const markMessageAsRead = (messageId: number) => {
  return apiService.put<void>(`/messages/${messageId}/read`)
}

export const getUnreadCount = () => {
  return apiService.get<number>('/messages/unread/count')
}