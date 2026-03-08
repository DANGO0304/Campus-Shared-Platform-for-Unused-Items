/**
 * 消息状态管理
 * 提供消息列表、会话管理和未读消息统计
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getConversations, getMessagesByType, markMessageAsRead, getUnreadCount } from '@/api/message'

/**
 * 会话类型
 */
export interface Conversation {
  otherUserId: number
  otherUserNickname: string
  otherUserAvatar?: string
  lastMessageContent: string
  lastMessageTime: string
  unreadCount: number
  relatedOrderId?: number
}

/**
 * 通知类型
 */
export interface Notification {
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

/**
 * 消息状态存储
 */
export const useMessageStore = defineStore('message', () => {
  // 状态
  const conversations = ref<Conversation[]>([])
  const notifications = ref<Notification[]>([])
  const unreadCount = ref(0)
  const loading = ref(false)
  const notificationLoading = ref(false)

  // 计算属性
  const hasUnread = computed(() => unreadCount.value > 0)
  const unreadConversations = computed(() => 
    conversations.value.filter(chat => chat.unreadCount > 0)
  )
  const unreadNotifications = computed(() => 
    notifications.value.filter(notification => !notification.isRead)
  )

  /**
   * 加载会话列表
   */
  async function loadConversations() {
    loading.value = true
    try {
      const data = await getConversations()
      conversations.value = data
      await loadUnreadCount()
    } catch (error) {
      console.error('加载会话失败:', error)
    } finally {
      loading.value = false
    }
  }

  /**
   * 加载通知列表
   */
  async function loadNotifications(userId?: number, page: number = 1, size: number = 100) {
    notificationLoading.value = true
    try {
      // 加载系统通知和订单通知
      const systemData = await getMessagesByType({ userId, type: 'SYSTEM', page, size })
      const orderData = await getMessagesByType({ userId, type: 'ORDER', page, size })
      
      // 合并并按时间排序
      const allNotifications = [...systemData.records, ...orderData.records]
      allNotifications.sort((a, b) => new Date(b.sendTime).getTime() - new Date(a.sendTime).getTime())
      
      // 直接替换通知列表，不进行分页
      notifications.value = allNotifications
    } catch (error) {
      console.error('加载通知失败:', error)
    } finally {
      notificationLoading.value = false
    }
  }

  /**
   * 加载未读消息数
   */
  async function loadUnreadCount() {
    try {
      const count = await getUnreadCount()
      unreadCount.value = count
    } catch (error) {
      console.error('加载未读消息数失败:', error)
    }
  }

  /**
   * 标记消息为已读
   */
  async function markAsRead(notificationId: number) {
    try {
      await markMessageAsRead(notificationId)
      const notification = notifications.value.find(n => n.id === notificationId)
      if (notification) {
        notification.isRead = true
        await loadUnreadCount()
      }
    } catch (error) {
      console.error('标记消息已读失败:', error)
    }
  }

  /**
   * 标记所有通知为已读
   */
  function markAllNotificationsAsRead() {
    notifications.value.forEach(notification => {
      notification.isRead = true
    })
    unreadCount.value -= unreadNotifications.value.length
  }

  /**
   * 添加新消息
   */
  function addMessage(message: Notification) {
    // 检查是否已存在该消息
    const existingIndex = notifications.value.findIndex(n => n.id === message.id)
    if (existingIndex === -1) {
      notifications.value.unshift(message)
    }
  }

  return {
    // 状态
    conversations,
    notifications,
    unreadCount,
    loading,
    notificationLoading,
    // 计算属性
    hasUnread,
    unreadConversations,
    unreadNotifications,
    // 方法
    loadConversations,
    loadNotifications,
    loadUnreadCount,
    markAsRead,
    markAllNotificationsAsRead,
    addMessage
  }
})
