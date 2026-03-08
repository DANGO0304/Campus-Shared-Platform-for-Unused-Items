<template>
  <div class="dashboard">
    <!-- 顶部导航栏 -->
    <TopNav title="数据统计" @click-left="goBack" />
    <div class="stats-grid">
      <div class="stats-item">
        <div class="number">{{ stats.userCount }}</div>
        <div class="label">用户总数</div>
      </div>
      <div class="stats-item">
        <div class="number">{{ stats.itemCount }}</div>
        <div class="label">物品总数</div>
      </div>
      <div class="stats-item">
        <div class="number">{{ stats.availableItemCount }}</div>
        <div class="label">可租物品</div>
      </div>
      <div class="stats-item">
        <div class="number">{{ stats.orderCount }}</div>
        <div class="label">订单总数</div>
      </div>
      <div class="stats-item">
        <div class="number">{{ stats.completedOrderCount }}</div>
        <div class="label">已完成订单</div>
      </div>
      <div class="stats-item">
        <div class="number">¥{{ stats.totalTransactionAmount.toFixed(2) }}</div>
        <div class="label">总交易额</div>
      </div>
    </div>

    <div class="chart-card">
      <h3>订单状态分布</h3>
      <div class="legend">
        <div v-for="(count, status) in stats.orderStatusStats" :key="status" class="legend-item">
          <span class="color-dot" :style="{ backgroundColor: getStatusColor(status) }"></span>
          <span>{{ getStatusText(status) }}: {{ count }}</span>
        </div>
      </div>
    </div>

    <div class="chart-card">
      <h3>物品分类统计</h3>
      <div class="category-list">
        <div v-for="(count, catId) in stats.itemCategoryStats" :key="catId" class="category-item">
          <span>分类 {{ catId }}: {{ count }} 件</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { showToast } from 'vant'
import { useRouter } from 'vue-router'
import TopNav from '@/components/TopNav.vue'
import { getDashboardStats } from '@/api/admin'

const router = useRouter()

const goBack = () => router.back()

const stats = ref({
  userCount: 0,
  itemCount: 0,
  availableItemCount: 0,
  orderCount: 0,
  completedOrderCount: 0,
  totalTransactionAmount: 0,
  orderStatusStats: {} as Record<string, number>,
  itemCategoryStats: {} as Record<string, number>
})

const getStatusText = (status: string) => {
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
const getStatusColor = (status: string) => {
  const map: Record<string, string> = {
    PENDING_CONFIRMATION: '#ffaa00',
    CONFIRMED: '#007aff',
    IN_PROGRESS: '#4cd964',
    AWAITING_RETURN: '#ff9500',
    COMPLETED: '#34c759',
    CANCELLED: '#999',
    DISPUTED: '#ff3b30'
  }
  return map[status] || '#999'
}

onMounted(async () => {
  try {
    const data = await getDashboardStats()
    stats.value = data
  } catch (error) {
    showToast('加载失败')
  }
})
</script>

<style scoped>
.dashboard {
  padding: 16px;
  background-color: #f5f5f5;
  min-height: 100vh;
}
.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin-bottom: 16px;
}
.stats-item {
  background: white;
  border-radius: 8px;
  padding: 16px;
  text-align: center;
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
}
.number {
  font-size: 24px;
  font-weight: bold;
  color: #007aff;
}
.label {
  font-size: 14px;
  color: #666;
  margin-top: 4px;
}
.chart-card {
  background: white;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 16px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
}
.chart-card h3 {
  margin: 0 0 16px 0;
  font-size: 16px;
}
.legend {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}
.legend-item {
  display: flex;
  align-items: center;
  font-size: 14px;
}
.color-dot {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  margin-right: 4px;
}
.category-list {
  font-size: 14px;
}
.category-item {
  padding: 8px 0;
  border-bottom: 1px solid #f5f5f5;
}
</style>