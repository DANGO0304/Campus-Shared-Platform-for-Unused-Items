<template>
  <div class="my-items-container">
    <div class="nav-bar">
      <van-icon name="arrow-left" @click="goBack" />
      <div class="nav-title">我的发布</div>
      <div class="nav-right"></div>
    </div>
    <div class="my-items">
      <van-tabs v-model:active="currentStatus" @change="handleStatusChange">
        <van-tab title="全部" name="ALL" />
        <van-tab title="可租" name="AVAILABLE" />
        <van-tab title="租借中" name="RENTING" />
        <van-tab title="已下架" name="OFF_SHELF" />
      </van-tabs>

      <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
        <van-list v-model:loading="loading" :finished="finished" finished-text="没有更多了" @load="onLoad">
          <van-card v-for="item in itemList" :key="item.id" :title="item.title" :price="`¥${item.pricePerUnit}/天`"
            :thumb="getImageUrl(item.mainImage)" @click="goDetail(item.id)">
            <template #tags>
              <van-tag :type="getStatusTagType(item.status)">{{ getStatusText(item.status) }}</van-tag>
            </template>
            <template #footer>
              <van-button v-if="item.status === 'AVAILABLE'" size="mini" type="warning"
                @click.stop="offShelf(item.id)">下架</van-button>
              <van-button v-if="item.status === 'AVAILABLE'" size="mini" type="primary"
                @click.stop="editItem(item.id)">编辑</van-button>
            </template>
          </van-card>
        </van-list>
      </van-pull-refresh>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { showConfirmDialog, showToast } from 'vant'
import { getUserItems, offShelfItem } from '@/api/item'
import { useUserStore } from '@/store/user'
import { getImageUrl } from '@/utils/image'

const router = useRouter()
const userStore = useUserStore()
const currentStatus = ref('ALL')
const itemList = ref<any[]>([])
const page = ref(1)
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)

const loadItems = async (reset = false) => {
  if (reset) {
    page.value = 1
    finished.value = false
    itemList.value = []
  }
  if (finished.value) return
  loading.value = true
  try {
    const data = await getUserItems(userStore.userId, page.value, 10)
    if (reset) {
      itemList.value = data.records
    } else {
      itemList.value.push(...data.records)
    }
    page.value++
    if (page.value > data.pages) finished.value = true
  } catch (error) {
    showToast('加载失败')
  } finally {
    loading.value = false
  }
}

const goBack = () => router.back()

const handleStatusChange = () => {
  // 这里可以根据状态过滤，如果后端支持则传参，暂时全部加载前端过滤
  loadItems(true)
}

const onLoad = () => loadItems()
const onRefresh = async () => {
  await loadItems(true)
  refreshing.value = false
}

const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    AVAILABLE: '可租',
    RENTING: '租借中',
    OFF_SHELF: '已下架'
  }
  return map[status] || status
}

const getStatusTagType = (status: string) => {
  const map: Record<string, 'primary' | 'success' | 'warning' | 'danger' | 'default'> = {
    AVAILABLE: 'success',
    RENTING: 'primary',
    OFF_SHELF: 'danger'
  }
  return map[status] || 'default'
}

const goDetail = (id: number) => router.push(`/item/${id}`)
const editItem = (id: number) => router.push(`/item/edit/${id}`)

const offShelf = (id: number) => {
  showConfirmDialog({
    title: '提示',
    message: '确定下架该物品吗？'
  }).then(async () => {
    await offShelfItem(id)
    showToast('已下架')
    loadItems(true)
  })
}
</script>

<style scoped>
.my-items-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.my-items {
  background-color: #f5f5f5;
  min-height: calc(100vh - 48px);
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
</style>