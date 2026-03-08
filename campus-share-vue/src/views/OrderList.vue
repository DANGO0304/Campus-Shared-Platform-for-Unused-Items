<template>
  <div class="order-list">
    <!-- 顶部导航栏 -->
    <TopNav title="我的订单" @click-left="goBack" />

    <!-- 角色切换 -->
    <van-tabs v-model:active="currentRole" @change="handleRoleChange" sticky>
      <van-tab title="全部" name="ALL" />
      <van-tab title="作为租借方" name="RENTER" />
      <van-tab title="作为物主" name="OWNER" />
    </van-tabs>

    <!-- 状态切换 -->
    <van-tabs v-model:active="currentStatus" @change="handleStatusChange" animated>
      <van-tab title="全部" name="ALL" />
      <van-tab title="待确认" name="PENDING_CONFIRMATION" />
      <van-tab title="已确认" name="CONFIRMED" />
      <van-tab title="租借中" name="IN_PROGRESS" />
      <van-tab title="待归还" name="AWAITING_RETURN" />
      <van-tab title="已完成" name="COMPLETED" />
      <van-tab title="已取消" name="CANCELLED" />
    </van-tabs>

    <!-- 订单列表 -->
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list
        v-model:loading="loading"
        :finished="finished"
        finished-text="没有更多了"
        @load="onLoad"
        :immediate-check="false"
      >
        <!-- 加载中骨架屏 -->
        <template v-if="loading && orderList.length === 0">
          <div v-for="i in 5" :key="`skeleton-${i}`" class="order-card skeleton">
            <div class="skeleton-image"></div>
            <div class="skeleton-content">
              <div class="skeleton-title"></div>
              <div class="skeleton-meta"></div>
              <div class="skeleton-footer"></div>
            </div>
          </div>
        </template>
        
        <!-- 空状态 -->
        <template v-else-if="orderList.length === 0 && !loading">
          <van-empty description="暂无订单" />
        </template>
        
        <!-- 订单列表 -->
        <template v-else>
          <div 
            v-for="order in orderList" 
            :key="order.id" 
            class="order-card"
            @click="goDetail(order.id)"
          >
            <div class="order-image">
              <img
                :src="getImageUrl(order?.item?.mainImage)"
                class="order-image-img"
                @error="handleImageError"
              />
            </div>
            <div class="order-content">
              <div class="order-header">
                <h3 class="order-title">{{ order?.item?.title || '未知物品' }}</h3>
                <van-tag :type="getStatusTagType(order?.status)">{{ getStatusText(order?.status) }}</van-tag>
              </div>
              <div class="order-meta">
                <span class="order-no">订单号: {{ order?.orderNo || '未知' }}</span>
                <span class="order-date">{{ formatDate(order?.createTime) }}</span>
              </div>
              <div class="order-info">
                <span class="rental-type">{{ getRentalTypeText(order?.rentalType) }}</span>
                <span class="rental-period">{{ formatDate(order?.startDate) }} 至 {{ formatDate(order?.endDate) }}</span>
              </div>
              <div class="order-footer">
                <span class="order-price">总计: ¥{{ order?.totalAmount || 0 }}</span>
                <span class="order-action">查看详情 ></span>
              </div>
            </div>
          </div>
        </template>
      </van-list>
    </van-pull-refresh>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getUserOrders } from '@/api/order'
import { getImageUrl } from '@/utils/image'
import TopNav from '@/components/TopNav.vue'

const router = useRouter()
const currentRole = ref('ALL')
const currentStatus = ref('ALL')
const orderList = ref<any[]>([])
const page = ref(1)
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)

const loadOrders = async (reset = false) => {
  if (reset) {
    page.value = 1
    finished.value = false
    orderList.value = []
  }
  if (finished.value) return
  loading.value = true
  try {
    const params: any = {
      role: currentRole.value,
      page: page.value,
      size: 10
    }
    if (currentStatus.value !== 'ALL') {
      params.status = currentStatus.value
    }
    const data = await getUserOrders(params)
    // 验证数据结构
    if (data && Array.isArray(data.records)) {
      if (reset) {
        orderList.value = data.records
      } else {
        orderList.value.push(...data.records)
      }
      // 验证pages属性
      if (typeof data.pages === 'number') {
        page.value++
        if (page.value > data.pages) finished.value = true
      } else {
        // 如果没有pages属性，默认只加载一页
        finished.value = true
      }
    } else {
      // 数据结构不符合预期，显示空状态
      if (reset) {
        orderList.value = []
      }
      finished.value = true
    }
  } catch (error) {
    console.error('加载订单失败:', error)
    showToast('加载失败，请重试')
    // 确保即使出错也能显示空状态
    if (reset) {
      orderList.value = []
    }
  } finally {
    loading.value = false
  }
}

const handleRoleChange = () => {
  loadOrders(true)
}

const handleStatusChange = () => {
  loadOrders(true)
}

const onLoad = () => loadOrders()

const onRefresh = async () => {
  await loadOrders(true)
  refreshing.value = false
}

const getStatusText = (status: string | undefined | null) => {
  if (!status) return '未知状态'
  const map: Record<string, string> = {
    PENDING_CONFIRMATION: '待确认',
    CONFIRMED: '已确认',
    IN_PROGRESS: '租借中',
    AWAITING_RETURN: '待归还',
    COMPLETED: '已完成',
    CANCELLED: '已取消',
    DISPUTED: '纠纷中'
  }
  return map[status] || status
}

const getStatusTagType = (status: string | undefined | null) => {
  if (!status) return 'default'
  const map: Record<string, 'primary' | 'success' | 'warning' | 'danger' | 'default'> = {
    PENDING_CONFIRMATION: 'warning',
    CONFIRMED: 'primary',
    IN_PROGRESS: 'success',
    AWAITING_RETURN: 'warning',
    COMPLETED: 'success',
    CANCELLED: 'danger',
    DISPUTED: 'danger'
  }
  return map[status] || 'default'
}

const getRentalTypeText = (rentalType: string | undefined | null) => {
  if (!rentalType) return '未知类型'
  const map: Record<string, string> = {
    DAILY: '日租',
    WEEKLY: '周租',
    MONTHLY: '月租',
    LONG_TERM: '长期'
  }
  return map[rentalType] || rentalType
}

const formatDate = (dateString: string | undefined | null) => {
  if (!dateString) return '未知日期'
  try {
    const date = new Date(dateString)
    return date.toLocaleDateString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit'
    })
  } catch (error) {
    return '未知日期'
  }
}

const goDetail = (id: number) => router.push(`/order/${id}`)

const goBack = () => router.back()

const handleImageError = (event: Event) => {
  const target = event.target as HTMLImageElement
  target.src = '/vite.svg'
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.order-list {
  background-color: #f5f5f5;
  min-height: 100vh;
  padding-bottom: 20px;
  margin-top: 10px; /* 为TopNav留出空间 */
}

/* 订单卡片 */
.order-card {
  display: flex;
  background-color: white;
  margin: 12px;
  padding: 16px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  cursor: pointer;
}

.order-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.order-image {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  margin-right: 12px;
  flex-shrink: 0;
}

.order-image img,
.order-image-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.order-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
}

.order-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0;
  line-height: 1.3;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  flex: 1;
  margin-right: 12px;
}

.order-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #666;
  margin-bottom: 8px;
}

.order-info {
  font-size: 12px;
  color: #666;
  margin-bottom: 8px;
  line-height: 1.4;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 4px;
}

.order-price {
  font-size: 16px;
  font-weight: 600;
  color: #ff4d4f;
}

.order-action {
  font-size: 14px;
  color: #1989fa;
}

/* 骨架屏样式 */
.skeleton {
  opacity: 0.7;
  animation: skeleton-loading 1.5s ease-in-out infinite;
}

.skeleton-image {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
  margin-right: 12px;
}

.skeleton-content {
  flex: 1;
}

.skeleton-title {
  width: 80%;
  height: 16px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
  border-radius: 4px;
  margin-bottom: 8px;
}

.skeleton-meta {
  width: 100%;
  height: 12px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
  border-radius: 4px;
  margin-bottom: 8px;
}

.skeleton-footer {
  width: 60%;
  height: 16px;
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

/* 响应式设计 */
@media (max-width: 768px) {
  .order-image {
    width: 70px;
    height: 70px;
  }
  
  .order-title {
    font-size: 14px;
  }
  
  .order-price {
    font-size: 14px;
  }
}
</style>