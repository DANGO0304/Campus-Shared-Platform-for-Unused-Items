<template>
  <div class="account-transactions">
    <!-- 顶部导航栏 -->
    <div class="nav-bar">
      <van-icon name="arrow-left" @click="goBack" />
      <div class="nav-title">交易流水</div>
      <div class="nav-right"></div>
    </div>

    <!-- 筛选 -->
    <div class="filter-bar">
      <van-popup v-model:show="showFilter" position="bottom">
        <div class="filter-content">
          <div class="filter-header">
            <h3>筛选</h3>
            <van-icon name="close" @click="showFilter = false" />
          </div>
          <div class="filter-section">
            <h4>交易类型</h4>
            <van-radio-group v-model="filterParams.type">
              <van-radio name="">全部</van-radio>
              <van-radio name="RECHARGE">充值</van-radio>
              <van-radio name="WITHDRAW">提现</van-radio>
              <van-radio name="RENTAL_FEE">租金</van-radio>
              <van-radio name="DEPOSIT">押金</van-radio>
            </van-radio-group>
          </div>
          <div class="filter-actions">
            <van-button type="default" @click="resetFilter">重置</van-button>
            <van-button type="primary" @click="applyFilter">确定</van-button>
          </div>
        </div>
      </van-popup>
      <van-button type="default" @click="showFilter = true">
        <van-icon name="filter" /> 筛选
      </van-button>
    </div>

    <!-- 交易列表 -->
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list
        v-model:loading="loading"
        :finished="finished"
        finished-text="没有更多了"
        @load="onLoad"
        :immediate-check="false"
      >
        <!-- 加载中骨架屏 -->
        <template v-if="loading && transactions.length === 0">
          <div v-for="i in 5" :key="`skeleton-${i}`" class="transaction-card skeleton">
            <div class="skeleton-date"></div>
            <div class="skeleton-content">
              <div class="skeleton-title"></div>
              <div class="skeleton-amount"></div>
            </div>
          </div>
        </template>
        
        <!-- 空状态 -->
        <template v-else-if="transactions.length === 0 && !loading">
          <van-empty description="暂无交易记录" />
        </template>
        
        <!-- 交易列表 -->
        <template v-else>
          <div 
            v-for="item in transactions" 
            :key="item.id" 
            class="transaction-card"
          >
            <div class="transaction-date">{{ formatDate(item.createTime) }}</div>
            <div class="transaction-content">
              <div class="transaction-title">
                <span>{{ getTransactionTypeText(item.type) }}</span>
                <van-tag :type="getTransactionTypeTag(item.type)">{{ getItemStatusText(item.status) }}</van-tag>
              </div>
              <div class="transaction-detail">{{ item.description }}</div>
              <div class="transaction-amount" :class="item.amount >= 0 ? 'income' : 'expense'">
                {{ item.amount >= 0 ? '+' : '' }}{{ item.amount.toFixed(2) }}元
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
import { getTransactions } from '@/api/account'

const router = useRouter()

const transactions = ref<any[]>([])
const page = ref(1)
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)
const showFilter = ref(false)

const filterParams = ref({
  type: ''
})

const loadTransactions = async (reset = false) => {
  if (reset) {
    page.value = 1
    finished.value = false
    transactions.value = []
  }
  if (finished.value) return
  loading.value = true
  try {
    const params: any = {
      type: filterParams.value.type || undefined,
      page: page.value,
      size: 10
    }
    const data = await getTransactions(params)
    if (reset) {
      transactions.value = data.records
    } else {
      transactions.value.push(...data.records)
    }
    page.value++
    if (page.value > data.pages) finished.value = true
  } catch (error) {
    showToast('加载失败，请重试')
  } finally {
    loading.value = false
  }
}

const onLoad = () => {
  loadTransactions()
}

const onRefresh = async () => {
  await loadTransactions(true)
  refreshing.value = false
}

const resetFilter = () => {
  filterParams.value = {
    type: ''
  }
}

const applyFilter = () => {
  showFilter.value = false
  loadTransactions(true)
}

const getTransactionTypeText = (type: string) => {
  const map: Record<string, string> = {
    RECHARGE: '充值',
    WITHDRAW: '提现',
    RENTAL_FEE: '租金',
    DEPOSIT: '押金'
  }
  return map[type] || type
}

const getTransactionTypeTag = (type: string) => {
  const map: Record<string, 'primary' | 'success' | 'warning' | 'danger' | 'default'> = {
    RECHARGE: 'success',
    WITHDRAW: 'primary',
    RENTAL_FEE: 'warning',
    DEPOSIT: 'primary'
  }
  return map[type] || 'default'
}

const getItemStatusText = (status: string) => {
  const map: Record<string, string> = {
    SUCCESS: '成功',
    PENDING: '处理中',
    FAILED: '失败'
  }
  return map[status] || status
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

const goBack = () => router.back()

onMounted(() => {
  loadTransactions()
})
</script>

<style scoped>
.account-transactions {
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
  width: 24px;
}

/* 筛选栏 */
.filter-bar {
  background-color: white;
  padding: 8px 16px;
  margin-bottom: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.filter-content {
  padding: 16px;
  padding-bottom: env(safe-area-inset-bottom, 16px);
}

.filter-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.filter-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
}

.filter-section {
  margin-bottom: 16px;
}

.filter-section h4 {
  margin: 0 0 8px 0;
  font-size: 14px;
  font-weight: 500;
  color: #666;
}

.filter-actions {
  display: flex;
  gap: 12px;
  margin-top: 24px;
}

.filter-actions .van-button {
  flex: 1;
}

/* 交易卡片 */
.transaction-card {
  background-color: white;
  margin: 12px;
  padding: 16px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.transaction-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.transaction-date {
  font-size: 12px;
  color: #999;
  margin-bottom: 8px;
}

.transaction-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.transaction-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.transaction-title span {
  font-weight: 500;
  color: #333;
}

.transaction-detail {
  font-size: 14px;
  color: #666;
  line-height: 1.4;
}

.transaction-amount {
  font-size: 16px;
  font-weight: 600;
  text-align: right;
}

.transaction-amount.income {
  color: #34c759;
}

.transaction-amount.expense {
  color: #ff3b30;
}

/* 骨架屏样式 */
.skeleton {
  opacity: 0.7;
  animation: skeleton-loading 1.5s ease-in-out infinite;
}

.skeleton-date {
  width: 120px;
  height: 12px;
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

.skeleton-amount {
  width: 80px;
  height: 16px;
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
  
  .filter-bar {
    padding: 8px 12px;
  }
  
  .transaction-card {
    margin: 8px;
    padding: 12px;
  }
}
</style>