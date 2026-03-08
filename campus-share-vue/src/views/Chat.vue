<template>
  <div class="chat">
    <!-- 顶部导航栏 -->
    <div class="nav-bar">
      <van-icon name="arrow-left" @click="goBack" />
      <div class="nav-title">{{ otherUserNickname || '聊天' }}</div>
      <div class="nav-right"></div>
    </div>

    <!-- 消息列表 -->
    <div class="message-list" ref="messageListRef">
      <!-- 空状态 -->
      <div v-if="messages.length === 0 && !loading" class="empty-state">
        <van-empty description="暂无消息" />
        <p class="empty-tip">开始和对方聊天吧</p>
      </div>

      <!-- 消息列表 -->
      <div
        v-for="msg in messages"
        :key="msg.id"
        class="message-item"
        :class="{ 'mine': msg.senderId === myId }"
      >
        <img :src="useGetImageUrl(msg.senderAvatar) || '/static/default-avatar.png'" class="avatar" alt="用户头像" />
        <div class="bubble">
          <div class="content">{{ msg.content }}</div>
          <div class="time">{{ formatTime(msg.sendTime) }}</div>
        </div>
      </div>
    </div>

    <!-- 输入区域 -->
    <div class="input-area">
      <van-field v-model="inputMsg" placeholder="输入消息..." @keyup.enter="handleSend" />
      <van-button type="primary" @click="handleSend">发送</van-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getMessages, sendMessage as apiSendMessage, markAsRead } from '@/api/message'
import { useUserStore } from '@/store/user'
import { useMessageStore } from '@/store/message'
import { formatDateTime } from '@/utils/date'
import { getImageUrl } from '@/utils/image'

// 确保 getImageUrl 函数可以在模板中使用
const useGetImageUrl = getImageUrl

const router = useRouter()
const props = defineProps<{
  userId?: string
  orderId?: string
}>()

const userStore = useUserStore()
const messageStore = useMessageStore()
const myId = userStore.userId
const otherUserId = props.userId ? Number(props.userId) : 0
const orderId = props.orderId ? Number(props.orderId) : undefined

const messages = ref<any[]>([])
const inputMsg = ref('')
const page = ref(1)
const hasMore = ref(true)
const loading = ref(false)
const messageListRef = ref<HTMLElement>()
const otherUserNickname = ref('')

const goBack = () => {
  router.back()
}

const loadMessages = async (reset = false) => {
  if (reset) {
    page.value = 1
    hasMore.value = true
    messages.value = []
  }
  if (!hasMore.value || !otherUserId) return
  loading.value = true
  try {
    const params: any = {
      userId: otherUserId,
      page: page.value,
      size: 20
    }
    if (orderId) {
      params.orderId = orderId
    }
    const data = await getMessages(params)
    const newMessages = data.records || []
    if (reset) {
      messages.value = newMessages.reverse()
    } else {
      messages.value = [...newMessages.reverse(), ...messages.value]
    }
    hasMore.value = page.value < data.pages
    page.value++
    
    // 提取对方昵称
    if (newMessages.length > 0 && !otherUserNickname.value) {
      const firstMsg = newMessages[0]
      if (firstMsg.senderId === otherUserId) {
        otherUserNickname.value = firstMsg.senderNickname
      } else if (firstMsg.receiverNickname) {
        otherUserNickname.value = firstMsg.receiverNickname
      }
    }
  } catch (error) {
    showToast('加载消息失败')
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

const handleSend = async () => {
  if (!inputMsg.value.trim() || !otherUserId) return
  try {
    const messageData: any = {
      receiverId: otherUserId,
      content: inputMsg.value
    }
    // if (orderId) {
    //   messageData.relatedOrderId = orderId
    // }
    const newMsg = await apiSendMessage(messageData)
    messages.value.push(newMsg)
    // 更新消息store
    messageStore.addMessage(newMsg)
    inputMsg.value = ''
    scrollToBottom()
  } catch (error) {
    showToast('发送失败，请重试')
  }
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messageListRef.value) {
      messageListRef.value.scrollTop = messageListRef.value.scrollHeight
    }
  })
}

const formatTime = (time: string) => formatDateTime(time, 'HH:mm')

onMounted(() => {
  if (otherUserId) {
    loadMessages(true)
    markAsRead(otherUserId)
  } else {
    showToast('用户信息错误')
    router.back()
  }
})
</script>

<style scoped>
.chat {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f5f5;
}

/* 顶部导航栏 */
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
  color: #333;
}

.nav-right {
  width: 40px;
  text-align: right;
}

/* 消息列表 */
.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 60vh;
  color: #999;
}

.empty-tip {
  margin-top: 12px;
  font-size: 14px;
}

/* 消息项 */
.message-item {
  display: flex;
  margin-bottom: 16px;
  align-items: flex-end;
}

.message-item.mine {
  flex-direction: row-reverse;
}

.message-item.mine .bubble {
  background-color: #007aff;
  color: white;
  border-bottom-right-radius: 4px;
  border-bottom-left-radius: 16px;
}

.message-item:not(.mine) .bubble {
  border-bottom-left-radius: 4px;
  border-bottom-right-radius: 16px;
}

.message-item.mine .avatar {
  margin-left: 12px;
  margin-right: 0;
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  margin-right: 12px;
  object-fit: cover;
}

.bubble {
  max-width: 70%;
  background-color: white;
  border-radius: 16px;
  padding: 10px 14px;
  position: relative;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
}

.content {
  font-size: 14px;
  line-height: 1.4;
}

.time {
  font-size: 10px;
  color: #999;
  text-align: right;
  margin-top: 4px;
}

.message-item.mine .time {
  color: rgba(255,255,255,0.7);
}

/* 输入区域 */
.input-area {
  display: flex;
  padding: 8px;
  background: white;
  border-top: 1px solid #eee;
  box-shadow: 0 -1px 4px rgba(0, 0, 0, 0.05);
}

.input-area .van-field {
  flex: 1;
  margin-right: 8px;
}

.input-area .van-button {
  white-space: nowrap;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .bubble {
    max-width: 80%;
  }
  
  .nav-bar {
    padding: 10px 16px;
  }
  
  .message-list {
    padding: 8px;
  }
  
  .input-area {
    padding: 6px;
  }
}
</style>