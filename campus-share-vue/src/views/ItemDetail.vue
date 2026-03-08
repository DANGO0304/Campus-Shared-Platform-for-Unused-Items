<template>
  <div class="item-detail">
    <!-- 顶部导航栏 -->
    <TopNav :title="item?.title || '物品详情'" @click-left="goBack">
      <template #right>
        <van-icon name="share-o" @click="shareItem" style="margin-right: 16px;" />
      </template>
    </TopNav>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <div class="skeleton swiper-skeleton"></div>
      <div class="info-card skeleton">
        <div class="skeleton-title"></div>
        <div class="skeleton-price"></div>
        <div class="skeleton-meta"></div>
        <div class="skeleton-description"></div>
      </div>
      <div class="owner-card skeleton">
        <div class="skeleton-avatar"></div>
        <div class="owner-info">
          <div class="skeleton-owner-name"></div>
          <div class="skeleton-owner-meta"></div>
        </div>
      </div>
    </div>

    <!-- 错误状态 -->
    <div v-else-if="error" class="error-container">
      <van-empty description="加载失败" />
      <van-button type="primary" @click="loadDetail">重试</van-button>
    </div>

    <!-- 物品详情 -->
    <div v-else-if="item">

      <!-- 图片轮播 -->
      <van-swipe class="swiper" :autoplay="3000" indicator-color="white">
        <van-swipe-item v-for="(img, idx) in item.images" :key="idx">
          <img :src="getImageUrl(img)" class="swiper-image" @error="handleImageError" />
        </van-swipe-item>
        <van-swipe-item v-if="!item.images?.length">
          <img src="/vite.svg" class="swiper-image" />
        </van-swipe-item>
      </van-swipe>

      <!-- 物品状态标签 -->
      <div v-if="item.status === 'RENTING'" class="status-badge">
        租借中
      </div>

      <div class="info-card">
        <h2 class="title">{{ item.title }}</h2>
        <div class="price-row">
          <span class="price">¥{{ item.pricePerUnit }}/天</span>
          <span class="deposit">押金 ¥{{ item.deposit }}</span>
        </div>
        <div class="meta-row">
          <div class="location">📍 {{ item.location }} ({{ campusAreaText }})</div>
          <div class="rental-type">🏠 {{ rentalTypeText }}</div>
        </div>
        <div class="condition">📦 成色：{{ conditionText }}</div>
        <div class="stats">👁 {{ item.viewCount }} 浏览 · ⭐ {{ item.favoriteCount }} 收藏</div>
        <div class="description">{{ item.description }}</div>
        <div class="create-time">发布时间：{{ formatDate(item.createTime) }}</div>
      </div>

      <div class="owner-card" @click="goUserProfile(item.owner.id)">
        <img :src="getImageUrl(item.owner?.avatarUrl) || '/static/default-avatar.png'" class="avatar" alt="用户头像" />
        <div class="owner-info">
          <div class="nickname">{{ item.owner?.nickname }}</div>
          <div class="credit">信用分：{{ item.owner?.creditLevel || '未评级' }}</div>
        </div>
        <van-icon name="arrow" />
      </div>

      <div class="action-bar">
        <van-button type="default" @click="toggleFavorite">
          <van-icon :name="item.isFavorited ? 'star' : 'star-o'" />
          {{ item.isFavorited ? '已收藏' : '收藏' }}
        </van-button>
        <van-button type="default" @click="contact" :disabled="item.status === 'RENTING'">联系</van-button>
        <van-button type="primary" @click="rent" :disabled="item.status === 'RENTING'">
          {{ item.status === 'RENTING' ? '已租借' : '租借' }}
        </van-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getItemDetail, favoriteItem, unfavoriteItem } from '@/api/item'
import { useUserStore } from '@/store/user'
import { getImageUrl } from '@/utils/image'
import TopNav from '@/components/TopNav.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const itemId = Number(route.params.id)

const item = ref<any>(null)
const loading = ref(true)
const error = ref(false)

const campusAreaText = computed(() =>
  item.value?.campusArea === 'HIGHER' ? '高要校区' : '鼎湖校区'
)

const conditionText = computed(() => {
  const map: Record<string, string> = {
    NEW: '全新', GOOD: '良好', FAIR: '一般', POOR: '较差'
  }
  return map[item.value?.conditionLevel] || item.value?.conditionLevel
})

const rentalTypeText = computed(() => {
  const map: Record<string, string> = {
    DAILY: '日租', WEEKLY: '周租', MONTHLY: '月租', LONG_TERM: '长期'
  }
  return map[item.value?.rentalType] || item.value?.rentalType
})

const loadDetail = async () => {
  loading.value = true
  error.value = false
  try {
    const res = await getItemDetail(itemId)
    item.value = res
  } catch (err) {
    error.value = true
    showToast('加载失败，请重试')
  } finally {
    loading.value = false
  }
}

const toggleFavorite = async () => {
  if (!userStore.isLoggedIn) {
    router.push('/login')
    return
  }

  try {
    showToast({ message: '处理中...' })
    if (item.value.isFavorited) {
      await unfavoriteItem(itemId)
      item.value.isFavorited = false
      item.value.favoriteCount--
      showToast('已取消收藏')
    } else {
      await favoriteItem(itemId)
      item.value.isFavorited = true
      item.value.favoriteCount++
      showToast('收藏成功')
    }
  } catch (err) {
    showToast('操作失败，请重试')
  }
}

const contact = () => {
  if (!userStore.isLoggedIn) {
    router.push({ name: 'Login' })
    return
  }
  router.push({ 
    name: 'Chat', 
    query: { 
      userId: item.value.owner.id.toString(), 
      orderId: item.value.id.toString() 
    } 
  })
}

const rent = () => {
  if (!userStore.isLoggedIn) {
    router.push({ name: 'Login' })
    return
  }
  router.push({ name: 'OrderCreate', params: { itemId } })
}

const goUserProfile = (userId: number) => {
  router.push({ name: 'UserProfile', query: { id: userId.toString() } })
}

const goBack = () => {
  router.back()
}

const shareItem = () => {
  showToast('分享功能开发中')
}

const handleImageError = (event: Event) => {
  const target = event.target as HTMLImageElement
  target.src = '/vite.svg'
}

const formatDate = (dateString: string) => {
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.item-detail {
  min-height: 100vh;
  padding-bottom: calc(120px + env(safe-area-inset-bottom, 0));
  background-color: #f5f5f5;
}

/* 轮播图 */
.swiper {
  height: 375px;
  margin-top: 46px;
  /* 适应TopNav的高度 */
}

.swiper-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 状态标签 */
.status-badge {
  position: absolute;
  top: 58px;
  /* 适应TopNav的高度 */
  right: 16px;
  background-color: #ff4d4f;
  color: white;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 14px;
  font-weight: 500;
  z-index: 10;
}

/* 信息卡片 */
.info-card {
  background: white;
  margin: 12px;
  padding: 16px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.title {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 12px;
  color: #333;
  line-height: 1.3;
}

.price-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
}

.price {
  font-size: 24px;
  font-weight: 600;
  color: #ff4d4f;
}

.deposit {
  font-size: 14px;
  color: #666;
  align-self: flex-end;
}

.meta-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.location,
.rental-type,
.condition,
.stats {
  font-size: 14px;
  color: #666;
  margin-bottom: 4px;
}

.description {
  font-size: 14px;
  color: #333;
  margin-top: 12px;
  line-height: 1.5;
  white-space: pre-wrap;
}

.create-time {
  font-size: 12px;
  color: #999;
  margin-top: 12px;
  text-align: right;
}

/* 所有者信息 */
.owner-card {
  background: white;
  margin: 12px;
  padding: 16px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  cursor: pointer;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.owner-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  margin-right: 12px;
}

.owner-info {
  flex: 1;
}

.nickname {
  font-weight: 600;
  margin-bottom: 4px;
  color: #333;
}

.credit {
  font-size: 12px;
  color: #666;
}

/* 操作栏 */
.action-bar {
  position: fixed;
  bottom: calc(60px + env(safe-area-inset-bottom, 0)); /* 为底部导航栏和安全区域留出空间 */
  left: 0;
  right: 0;
  display: flex;
  background: white;
  padding: 12px 16px;
  gap: 12px;
  border-top: 1px solid #eee;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
  z-index: 101; /* 确保在底部导航栏之上 */
}

.action-bar .van-button {
  flex: 1;
}

/* 加载状态 */
.loading-container {
  padding-bottom: 80px;
}

.skeleton {
  opacity: 0.7;
  animation: skeleton-loading 1.5s ease-in-out infinite;
}

.swiper-skeleton {
  height: 375px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
}

.skeleton-title {
  width: 80%;
  height: 20px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
  border-radius: 4px;
  margin-bottom: 12px;
}

.skeleton-price {
  width: 60%;
  height: 24px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
  border-radius: 4px;
  margin-bottom: 12px;
}

.skeleton-meta {
  width: 100%;
  height: 14px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
  border-radius: 4px;
  margin-bottom: 8px;
}

.skeleton-description {
  width: 100%;
  height: 60px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
  border-radius: 4px;
  margin-top: 12px;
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

.skeleton-owner-name {
  width: 120px;
  height: 16px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
  border-radius: 4px;
  margin-bottom: 8px;
}

.skeleton-owner-meta {
  width: 80px;
  height: 12px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
  border-radius: 4px;
}

@keyframes skeleton-loading {
  0% {
    background-position: 200% 0;
  }

  100% {
    background-position: -200% 0;
  }
}

/* 错误状态 */
.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 80vh;
  gap: 20px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .swiper {
    height: 250px;
  }

  .title {
    font-size: 18px;
  }

  .price {
    font-size: 20px;
  }

  .action-bar {
    padding: 8px 16px;
  }
}
</style>