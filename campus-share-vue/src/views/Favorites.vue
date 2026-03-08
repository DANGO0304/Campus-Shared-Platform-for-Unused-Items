<template>
  <div class="favorites-container">
    <!-- 顶部导航栏 -->
    <TopNav title="我的收藏" @click-left="goBack" />
    <div class="favorites">
      <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
        <van-list
          v-model:loading="loading"
          :finished="finished"
          finished-text="没有更多了"
          @load="onLoad"
        >
          <van-card
            v-for="item in itemList"
            :key="item.id"
            :title="item.title"
            :price="`¥${item.pricePerUnit}/天`"
            :thumb="getImageUrl(item.mainImage)"
            @click="goDetail(item.id)"
          >
            <template #footer>
              <van-button size="mini" type="danger" @click.stop="unfavorite(item.id)">取消收藏</van-button>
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
import { showToast, showConfirmDialog } from 'vant'
import { getUserFavorites, unfavoriteItem } from '@/api/item'
import { getImageUrl } from '@/utils/image'
import TopNav from '@/components/TopNav.vue'

const router = useRouter()
const goBack = () => router.back()
const itemList = ref<any[]>([])
const page = ref(1)
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)

const loadFavorites = async (reset = false) => {
  if (reset) {
    page.value = 1
    finished.value = false
    itemList.value = []
  }
  if (finished.value) return
  loading.value = true
  try {
    const data = await getUserFavorites(page.value, 10)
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

const onLoad = () => loadFavorites()
const onRefresh = async () => {
  await loadFavorites(true)
  refreshing.value = false
}

const goDetail = (id: number) => router.push(`/item/${id}`)

const unfavorite = (id: number) => {
  showConfirmDialog({
    title: '提示',
    message: '确定取消收藏吗？'
  }).then(async () => {
    await unfavoriteItem(id)
    showToast('已取消收藏')
    loadFavorites(true)
  })
}
</script>

<style scoped>
.favorites-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.favorites {
  background-color: #f5f5f5;
  min-height: calc(100vh - 48px);
}
</style>