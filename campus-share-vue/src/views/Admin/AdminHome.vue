<template>
  <div class="admin-home">
    <!-- 顶部导航栏 -->
    <van-nav-bar title="管理后台" fixed :left-text="'返回'" @click-left="goBack" />
    
    <div class="content">
      <div class="stats-grid">
        <div class="stats-item" @click="goUserManage">
          <div class="number">{{ stats.userCount }}</div>
          <div class="label">用户总数</div>
        </div>
        <div class="stats-item" @click="goItemAudit">
          <div class="number">{{ stats.itemCount }}</div>
          <div class="label">物品总数</div>
        </div>
        <div class="stats-item" @click="goOrderList">
          <div class="number">{{ stats.orderCount }}</div>
          <div class="label">订单总数</div>
        </div>
        <div class="stats-item" @click="goComplaint">
          <div class="number">{{ pendingComplaintCount }}</div>
          <div class="label">待处理举报</div>
        </div>
      </div>

      <van-cell-group inset>
        <van-cell title="用户管理" is-link @click="goUserManage" />
        <van-cell title="物品审核" is-link @click="goItemAudit" />
        <van-cell title="举报处理" is-link @click="goComplaint" />
        <van-cell title="数据统计" is-link @click="goDashboard" />
      </van-cell-group>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getDashboardStats } from '@/api/admin'

const router = useRouter()
const stats = ref({
  userCount: 0,
  itemCount: 0,
  orderCount: 0,
  orderStatusStats: {} as Record<string, number>
})
const pendingComplaintCount = ref(0)

const loadStats = async () => {
  try {
    const data = await getDashboardStats()
    stats.value = data
    pendingComplaintCount.value = data.orderStatusStats?.PENDING || 0
  } catch (error) {
    showToast('加载失败')
  }
}

const goBack = () => router.push('/')
const goUserManage = () => router.push('/admin/users')
const goItemAudit = () => router.push('/admin/items')
const goOrderList = () => router.push('/orders?role=ALL')
const goComplaint = () => router.push('/admin/complaints')
const goDashboard = () => router.push('/admin/dashboard')

onMounted(() => {
  loadStats()
})
</script>

<style scoped>
.admin-home {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.content {
  padding: 16px;
  padding-top: 70px; /* 为顶部导航栏留出空间 */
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
  cursor: pointer;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.stats-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
}

.number {
  font-size: 28px;
  font-weight: bold;
  color: #007aff;
}

.label {
  font-size: 14px;
  color: #666;
  margin-top: 4px;
}
</style>