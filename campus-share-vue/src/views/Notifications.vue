<template>
  <div class="notifications">
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list
        v-model:loading="loading"
        :finished="finished"
        finished-text="没有更多了"
        @load="onLoad"
      >
        <van-cell
          v-for="item in list"
          :key="item.id"
          :title="item.title || '系统通知'"
          :label="item.content"
          @click="goDetail(item)"
        >
          <template #right-icon>
            <div class="time">{{ formatTime(item.sendTime) }}</div>
          </template>
          <template #extra>
            <van-badge v-if="!item.isRead" dot />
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
import { getMessagesByType, markMessageAsRead } from '@/api/message'
import { timeAgo } from '@/utils/date'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const list = ref<any[]>([])
const page = ref(1)
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)

const loadNotifications = async (reset = false) => {
  if (reset) {
    page.value = 1
    finished.value = false
    list.value = []
  }
  if (finished.value) return
  loading.value = true
  try {
    const params = {
      userId: userStore.userId,
      type: 'SYSTEM',
      page: page.value,
      size: 10
    }
    const data = await getMessagesByType(params)
    if (reset) {
      list.value = data.records
    } else {
      list.value.push(...data.records)
    }
    page.value++
    if (page.value > data.pages) finished.value = true
  } catch (error) {
    showToast('加载失败')
  } finally {
    loading.value = false
  }
}

const onLoad = () => loadNotifications()
const onRefresh = async () => {
  await loadNotifications(true)
  refreshing.value = false
}

const formatTime = (time: string) => timeAgo(time)

const goDetail = async (item: any) => {
  if (!item.isRead) {
    await markMessageAsRead(item.id)
    item.isRead = true
  }
  if (item.relatedOrderId) {
    router.push(`/order/${item.relatedOrderId}`)
  }
}
</script>

<style scoped>
.time {
  font-size: 12px;
  color: #999;
}
</style>