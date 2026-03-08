<template>
  <div class="conversations">
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list
        v-model:loading="loading"
        :finished="finished"
        finished-text="没有更多了"
        @load="onLoad"
      >
        <van-cell
          v-for="conv in list"
          :key="conv.otherUserId"
          :title="conv.otherUserNickname"
          :label="conv.lastMessageContent"
          @click="goChat(conv)"
        >
          <template #icon>
            <img :src="conv.otherUserAvatar || '/static/default-avatar.png'" class="avatar" />
          </template>
          <template #right-icon>
            <div>
              <div class="time">{{ formatTime(conv.lastMessageTime) }}</div>
              <van-badge v-if="conv.unreadCount" :content="conv.unreadCount" />
            </div>
          </template>
        </van-cell>
      </van-list>
    </van-pull-refresh>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getConversations } from '@/api/message'
import { timeAgo } from '@/utils/date'

const router = useRouter()
const list = ref<any[]>([])
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)

const loadConversations = async (reset = false) => {
  if (reset) {
    list.value = []
  }
  loading.value = true
  try {
    const data = await getConversations()
    list.value = data
    finished.value = true // 一次性加载完
  } catch (error) {
    showToast('加载失败')
  } finally {
    loading.value = false
  }
}

const onLoad = () => loadConversations()
const onRefresh = async () => {
  await loadConversations(true)
  refreshing.value = false
}

const formatTime = (time: string) => timeAgo(time)

const goChat = (conv: any) => {
  router.push(`/chat?userId=${conv.otherUserId}&orderId=${conv.relatedOrderId || ''}`)
}
</script>

<style scoped>
.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  margin-right: 12px;
}
.time {
  font-size: 12px;
  color: #999;
}
</style>