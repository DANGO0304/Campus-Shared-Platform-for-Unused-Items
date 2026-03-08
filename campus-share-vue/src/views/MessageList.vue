<template>
  <div class="message-list">
    <!-- 顶部导航栏 -->
    <div class="nav-bar">
      <van-icon name="arrow-left" @click="goBack" />
      <div class="nav-title">消息</div>
      <div class="nav-right">
        <van-button size="small" type="primary" @click="markAllRead">全部已读</van-button>
      </div>
    </div>

    <!-- 消息标签页 -->
    <van-tabs v-model:active="activeTab" @change="handleTabChange">
      <van-tab title="会话" name="chat" />
      <van-tab title="通知" name="notification" />
    </van-tabs>

    <!-- 会话列表 -->
    <div v-if="activeTab === 'chat'">
      <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
        <van-list
          v-model:loading="loading"
          :finished="finished"
          finished-text="没有更多了"
          @load="onLoad"
          :immediate-check="false"
        >
          <!-- 加载中骨架屏 -->
          <template v-if="loading && chatList.length === 0">
            <div v-for="i in 5" :key="`skeleton-${i}`" class="chat-item skeleton">
              <div class="skeleton-avatar"></div>
              <div class="skeleton-content">
                <div class="skeleton-name"></div>
                <div class="skeleton-message"></div>
                <div class="skeleton-time"></div>
              </div>
            </div>
          </template>
          
          <!-- 空状态 -->
          <template v-else-if="chatList.length === 0 && !loading">
            <van-empty description="暂无会话" />
          </template>
          
          <!-- 会话列表 -->
          <template v-else>
            <div 
              v-for="chat in chatList" 
              :key="chat.otherUserId" 
              class="chat-item"
              @click="goChat(chat.otherUserId, chat.relatedOrderId)"
            >
              <img
                :src="getImageUrl(chat.otherUserAvatar) || '/static/default-avatar.png'"
                class="avatar"
                alt="用户头像"
              />
              <div class="chat-content">
                <div class="chat-header">
                  <h3 class="name">{{ chat.otherUserNickname }}</h3>
                  <span class="time">{{ formatTime(chat.lastMessageTime) }}</span>
                </div>
                <div class="last-message">{{ chat.lastMessageContent }}</div>
              </div>
              <div v-if="chat.unreadCount > 0" class="unread-badge">{{ chat.unreadCount }}</div>
            </div>
          </template>
        </van-list>
      </van-pull-refresh>
    </div>

    <!-- 通知列表 -->
    <div v-else-if="activeTab === 'notification'">
      <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
        <van-list
          v-model:loading="loading"
          :finished="finished"
          finished-text="没有更多了"
          @load="onLoad"
          :immediate-check="false"
        >
          <!-- 加载中骨架屏 -->
          <template v-if="loading && notificationList.length === 0">
            <div v-for="i in 5" :key="`skeleton-${i}`" class="notification-item skeleton">
              <div class="skeleton-icon"></div>
              <div class="skeleton-content">
                <div class="skeleton-title"></div>
                <div class="skeleton-message"></div>
                <div class="skeleton-time"></div>
              </div>
            </div>
          </template>
          
          <!-- 空状态 -->
          <template v-else-if="notificationList.length === 0 && !loading">
            <van-empty description="暂无通知" />
          </template>
          
          <!-- 通知列表 -->
          <template v-else>
            <div 
              v-for="notification in notificationList" 
              :key="notification.id" 
              class="notification-item"
              :class="{ 'unread': !notification.isRead }"
              @click="markAsRead(notification.id)"
            >
              <div class="notification-icon" :class="getNotificationIcon(notification.messageType)">
                <van-icon :name="getNotificationIconName(notification.messageType)" />
              </div>
              <div class="notification-content">
                <h3 class="title">{{ notification.senderNickname }}</h3>
                <p class="message">{{ notification.content }}</p>
                <span class="time">{{ formatTime(notification.sendTime) }}</span>
              </div>
              <div v-if="!notification.isRead" class="unread-dot"></div>
            </div>
          </template>
        </van-list>
      </van-pull-refresh>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { useUserStore } from '@/store/user'
import { useMessageStore } from '@/store/message'
import { getImageUrl } from '@/utils/image'

const router = useRouter()
const userStore = useUserStore()
const messageStore = useMessageStore()

const activeTab = ref('chat')
const page = ref(1)
const finished = ref(false)
const refreshing = ref(false)
const loading = ref(false)

// 计算属性
const chatList = computed(() => messageStore.conversations)
const notificationList = computed(() => messageStore.notifications)

// 监听 activeTab 变化，更新 loading 状态
watch(() => activeTab.value, () => {
  loading.value = activeTab.value === 'chat' ? messageStore.loading : messageStore.notificationLoading
})

// 监听 store 中的 loading 状态变化
watch(() => [messageStore.loading, messageStore.notificationLoading], () => {
  loading.value = activeTab.value === 'chat' ? messageStore.loading : messageStore.notificationLoading
})

const loadData = async (reset = false) => {
  if (reset) {
    page.value = 1
    finished.value = false
  }
  if (finished.value) return
  try {
    if (activeTab.value === 'chat') {
      await messageStore.loadConversations()
      finished.value = true
    } else {
      // 只有登录用户才能获取通知
      if (userStore.isLoggedIn) {
        // 加载通知一次
        await messageStore.loadNotifications(userStore.userId, page.value, 10)
        finished.value = true
      } else {
        // 未登录状态显示空数据
        finished.value = true
      }
    }
  } catch (error) {
    showToast('加载失败，请重试')
  }
}

const handleTabChange = () => {
  loadData(true)
}

const onLoad = () => {
  loadData()
}

const onRefresh = async () => {
  await loadData(true)
  refreshing.value = false
}

const goChat = (userId: number, orderId?: number) => {
  const query: any = { userId: userId.toString() }
  if (orderId) {
    query.orderId = orderId.toString()
  }
  router.push({ name: 'Chat', query })
}

const markAsRead = async (notificationId: number) => {
  try {
    await messageStore.markAsRead(notificationId)
    showToast('已标记为已读')
  } catch (error) {
    showToast('操作失败')
  }
}

const markAllRead = async () => {
  if (activeTab.value === 'notification') {
    try {
      messageStore.markAllNotificationsAsRead()
      showToast('全部已读')
    } catch (error) {
      showToast('操作失败')
    }
  }
}

const getNotificationIcon = (type: string) => {
  const map: Record<string, string> = {
    ORDER: 'order-icon',
    SYSTEM: 'system-icon',
    AUDIT: 'audit-icon'
  }
  return map[type] || 'default-icon'
}

const getNotificationIconName = (type: string) => {
  const map: Record<string, string> = {
    ORDER: 'orders-o',
    SYSTEM: 'bell-o',
    AUDIT: 'check-circle-o'
  }
  return map[type] || 'bell-o'
}

const formatTime = (time: string) => {
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  
  if (diff < 60000) {
    return '刚刚'
  } else if (diff < 3600000) {
    return `${Math.floor(diff / 60000)}分钟前`
  } else if (diff < 86400000) {
    return `${Math.floor(diff / 3600000)}小时前`
  } else if (diff < 604800000) {
    return `${Math.floor(diff / 86400000)}天前`
  } else {
    return date.toLocaleDateString('zh-CN')
  }
}

const goBack = () => router.back()

onMounted(() => {
  if (userStore.isLoggedIn) {
    loadData()
  }
})
</script>

<style scoped>
.message-list {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 20px;
}

/* 导航栏 */
.nav-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background-color: white;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.nav-title {
  font-size: 16px;
  font-weight: 600;
}

.nav-right {
  width: 80px;
  text-align: right;
}

/* 会话列表 */
.chat-item {
  display: flex;
  align-items: center;
  background-color: white;
  padding: 16px;
  border-bottom: 1px solid #f5f5f5;
  transition: all 0.3s ease;
  cursor: pointer;
}

.chat-item:hover {
  background-color: #f9f9f9;
}

.avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  margin-right: 12px;
}

.chat-content {
  flex: 1;
  min-width: 0;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.name {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  flex: 1;
  margin-right: 12px;
}

.time {
  font-size: 12px;
  color: #999;
}

.last-message {
  font-size: 14px;
  color: #666;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.unread-badge {
  background-color: #ff3b30;
  color: white;
  font-size: 12px;
  font-weight: 600;
  min-width: 20px;
  height: 20px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-left: 8px;
}

/* 通知列表 */
.notification-item {
  display: flex;
  align-items: flex-start;
  background-color: white;
  padding: 16px;
  border-bottom: 1px solid #f5f5f5;
  transition: all 0.3s ease;
  cursor: pointer;
  position: relative;
}

.notification-item:hover {
  background-color: #f9f9f9;
}

.notification-item.unread {
  background-color: #f0f9ff;
}

.notification-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  flex-shrink: 0;
}

.order-icon {
  background-color: #e8f4ff;
  color: #007aff;
}

.system-icon {
  background-color: #e8f6e8;
  color: #34c759;
}

.audit-icon {
  background-color: #fff3e0;
  color: #ff9500;
}

.default-icon {
  background-color: #f5f5f5;
  color: #666;
}

.notification-content {
  flex: 1;
  min-width: 0;
}

.title {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  margin: 0 0 4px 0;
}

.message {
  font-size: 14px;
  color: #666;
  margin: 0 0 8px 0;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  line-clamp: 2;
}

.notification-content .time {
  font-size: 12px;
  color: #999;
}

.unread-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #ff3b30;
  position: absolute;
  top: 20px;
  right: 16px;
}

/* 骨架屏样式 */
.skeleton {
  opacity: 0.7;
  animation: skeleton-loading 1.5s ease-in-out infinite;
}

.skeleton-avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
  margin-right: 12px;
}

.skeleton-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
  margin-right: 12px;
}

.skeleton-content {
  flex: 1;
}

.skeleton-name {
  width: 80%;
  height: 16px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
  border-radius: 4px;
  margin-bottom: 8px;
}

.skeleton-title {
  width: 60%;
  height: 16px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
  border-radius: 4px;
  margin-bottom: 8px;
}

.skeleton-message {
  width: 100%;
  height: 14px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
  border-radius: 4px;
  margin-bottom: 8px;
}

.skeleton-time {
  width: 40%;
  height: 12px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
  border-radius: 4px;
  align-self: flex-end;
}

@keyframes skeleton-loading {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}

/* 空状态 */
.van-empty {
  padding: 60px 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .nav-bar {
    padding: 10px 16px;
  }
  
  .chat-item,
  .notification-item {
    padding: 12px 16px;
  }
  
  .avatar {
    width: 40px;
    height: 40px;
  }
  
  .notification-icon {
    width: 32px;
    height: 32px;
  }
  
  .name,
  .title {
    font-size: 14px;
  }
  
  .last-message,
  .message {
    font-size: 12px;
  }
}
</style>