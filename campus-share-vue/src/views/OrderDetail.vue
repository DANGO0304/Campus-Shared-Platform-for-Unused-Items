<template>
  <div class="order-detail">
    <!-- 加载状态 -->
    <div v-if="!order" class="loading-container">
      <van-loading type="spinner" color="#1989fa" size="40px" />
      <p class="loading-text">加载订单详情...</p>
    </div>
    
    <div v-else>
      <div class="status-bar" :class="order.status">
        <div class="status-text">{{ statusText }}</div>
        <div class="status-desc" v-if="order.status === 'PENDING_CONFIRMATION'">等待物主确认订单</div>
        <div class="status-desc" v-else-if="order.status === 'CONFIRMED'">请按时取货</div>
        <div class="status-desc" v-else-if="order.status === 'IN_PROGRESS'">租借中，请注意归还时间</div>
        <div class="status-desc" v-else-if="order.status === 'AWAITING_RETURN'">等待归还确认</div>
        <div class="status-desc" v-else-if="order.status === 'COMPLETED'">订单已完成</div>
        <div class="status-desc" v-else-if="order.status === 'CANCELLED'">订单已取消</div>
        <div class="status-desc" v-else-if="order.status === 'DISPUTED'">订单存在纠纷</div>
      </div>

      <div class="card">
        <div class="row">订单号：{{ order.orderNo }}</div>
        <div class="row">物品：{{ order.item.title }}</div>
        <div class="row">租借日期：{{ order.startDate }} 至 {{ order.endDate }}</div>
        <div class="row">租借天数：{{ order.rentalDays }} 天</div>
        <div class="row">租金总额：<span class="price">¥{{ order.totalAmount }}</span></div>
        <div class="row">押金：<span class="deposit">¥{{ order.depositAmount }}</span></div>
        <div class="row" v-if="order.actualReturnDate">实际归还：{{ order.actualReturnDate }}</div>
      </div>

    <div class="card">
      <div class="user-row" @click="goUserProfile(order.renter.id)">
        <img :src="getImageUrl(order.renter.avatarUrl) || '/static/default-avatar.png'" class="avatar" />
        <span>租借方：{{ order.renter.nickname }}</span>
      </div>
      <div class="user-row" @click="goUserProfile(order.owner.id)">
        <img :src="getImageUrl(order.owner.avatarUrl) || '/static/default-avatar.png'" class="avatar" />
        <span>物主：{{ order.owner.nickname }}</span>
      </div>
    </div>

    <div class="card">
      <h3 class="card-title">订单状态历史</h3>
      <div class="timeline">
        <div class="timeline-item active">
          <div class="timeline-dot"></div>
          <div class="timeline-content">
            <div class="timeline-title">订单创建</div>
            <div class="timeline-time">{{ order.createTime }}</div>
          </div>
        </div>
        
        <div class="timeline-item" :class="{ active: order.status !== 'PENDING_CONFIRMATION' && order.status !== 'CANCELLED' }">
          <div class="timeline-dot"></div>
          <div class="timeline-content">
            <div class="timeline-title">订单确认</div>
            <div class="timeline-time">{{ order.ownerConfirmTime || '待确认' }}</div>
          </div>
        </div>
        
        <div class="timeline-item" :class="{ active: order.status !== 'PENDING_CONFIRMATION' && order.status !== 'CONFIRMED' && order.status !== 'CANCELLED' }">
          <div class="timeline-dot"></div>
          <div class="timeline-content">
            <div class="timeline-title">确认取货</div>
            <div class="timeline-time">{{ order.renterConfirmTime || '待取货' }}</div>
          </div>
        </div>
        
        <div class="timeline-item" :class="{ active: order.status === 'COMPLETED' || order.status === 'CANCELLED' }">
          <div class="timeline-dot"></div>
          <div class="timeline-content">
            <div class="timeline-title">{{ order.status === 'CANCELLED' ? '订单取消' : '确认归还' }}</div>
            <div class="timeline-time">{{ order.status === 'CANCELLED' ? order.cancelTime : order.actualReturnDate || '待归还' }}</div>
            <div v-if="order.status === 'CANCELLED'" class="timeline-reason">取消原因：{{ order.cancelReason }}</div>
          </div>
        </div>
      </div>
    </div>

    <div class="action-buttons">
      <template v-if="order.status === 'PENDING_CONFIRMATION'">
        <van-button v-if="isOwner" type="primary" block @click="confirmOrder" :loading="loading.confirm">确认订单</van-button>
        <van-button type="danger" block @click="showCancel" :loading="loading.cancel">取消订单</van-button>
      </template>
      <template v-else-if="order.status === 'CONFIRMED'">
        <van-button v-if="isRenter" type="primary" block @click="pickupOrder" :loading="loading.pickup">确认取货</van-button>
        <van-button type="danger" block @click="showCancel" :loading="loading.cancel">取消订单</van-button>
      </template>
      <template v-else-if="order.status === 'IN_PROGRESS' || order.status === 'AWAITING_RETURN'">
        <van-button v-if="isOwner" type="primary" block @click="returnOrder" :loading="loading.return">确认归还</van-button>
      </template>
      <template v-else-if="order.status === 'COMPLETED'">
        <van-button v-if="!hasEvaluated" type="primary" block @click="goEvaluate">去评价</van-button>
      </template>
    </div>

    <van-dialog v-model:show="cancelDialog" title="取消订单" show-cancel-button @confirm="cancelOrder" :confirm-button-loading="loading.cancel">
      <van-field v-model="selectedReason" readonly placeholder="选择取消原因" @click="showReasonPicker = true" />
      <van-field v-model="customReason" placeholder="其他原因（选填）" v-if="selectedReason === '其他'" />
      
      <van-popup v-model:show="showReasonPicker" position="bottom">
        <van-picker
          v-model="reasonValue"
          :columns="cancellationReasons"
          title="选择取消原因"
          @confirm="confirmReason"
          @cancel="showReasonPicker = false"
        />
      </van-popup>
    </van-dialog>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getOrderDetail, 
    confirmOrder as apiConfirmOrder, 
    pickupOrder as apiPickupOrder, 
    returnOrder as apiReturnOrder, 
    cancelOrder as apiCancelOrder } from '@/api/order'
import { useUserStore } from '@/store/user'
import { getImageUrl } from '@/utils/image'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const orderId = Number(route.params.id)

const order = ref<any>(null)
const cancelDialog = ref(false)
const hasEvaluated = ref(false) // 需从后端获取，简化暂时false
const loading = ref({
  confirm: false,
  pickup: false,
  return: false,
  cancel: false
})

// 取消原因相关
const selectedReason = ref('')
const customReason = ref('')
const showReasonPicker = ref(false)
const reasonValue = ref([])
const cancellationReasons = [
  { text: '改变主意，不需要了', value: '改变主意，不需要了' },
  { text: '找到了更合适的物品', value: '找到了更合适的物品' },
  { text: '时间安排冲突', value: '时间安排冲突' },
  { text: '物品信息与描述不符', value: '物品信息与描述不符' },
  { text: '其他', value: '其他' }
]

const isOwner = computed(() => order.value?.owner?.id === userStore.userId)
const isRenter = computed(() => order.value?.renter?.id === userStore.userId)
const statusText = computed(() => {
  const map: Record<string, string> = {
    PENDING_CONFIRMATION: '待确认',
    CONFIRMED: '已确认',
    IN_PROGRESS: '租借中',
    AWAITING_RETURN: '待归还',
    COMPLETED: '已完成',
    CANCELLED: '已取消',
    DISPUTED: '纠纷中'
  }
  return map[order.value?.status] || order.value?.status
})

const loadDetail = async () => {
  try {
    const res = await getOrderDetail(orderId)
    order.value = res
  } catch (error) {
    showToast('加载订单详情失败，请重试')
  }
}

const confirmOrder = async () => {
  try {
    loading.value.confirm = true
    await apiConfirmOrder(orderId)
    showToast('已确认')
    loadDetail()
  } catch (error) {
    showToast('确认订单失败，请重试')
  } finally {
    loading.value.confirm = false
  }
}

const pickupOrder = async () => {
  try {
    loading.value.pickup = true
    await apiPickupOrder(orderId)
    showToast('已取货')
    loadDetail()
  } catch (error) {
    showToast('确认取货失败，请重试')
  } finally {
    loading.value.pickup = false
  }
}

const returnOrder = async () => {
  try {
    loading.value.return = true
    await apiReturnOrder(orderId)
    showToast('已确认归还')
    loadDetail()
  } catch (error) {
    showToast('确认归还失败，请重试')
  } finally {
    loading.value.return = false
  }
}

const showCancel = () => {
  cancelDialog.value = true
  selectedReason.value = ''
  customReason.value = ''
  reasonValue.value = []
}

const confirmReason = () => {
  selectedReason.value = reasonValue.value[0]
  showReasonPicker.value = false
}

const cancelOrder = async () => {
  if (!selectedReason.value) {
    showToast('请选择取消原因')
    return
  }
  
  const finalReason = selectedReason.value === '其他' ? customReason.value || '其他' : selectedReason.value
  
  try {
    loading.value.cancel = true
    await apiCancelOrder(orderId, { reason: finalReason })
    showToast('订单已取消')
    cancelDialog.value = false
    selectedReason.value = ''
    customReason.value = ''
    loadDetail()
  } catch (error) {
    showToast('取消订单失败，请重试')
  } finally {
    loading.value.cancel = false
  }
}

const goEvaluate = () => router.push(`/order/evaluate/${orderId}`)
const goUserProfile = (userId: number) => router.push(`/profile?id=${userId}`)

onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.order-detail {
  min-height: 100vh;
  padding-bottom: 80px;
  background-color: #f5f5f5;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 80vh;
  padding: 20px;
}

.loading-text {
  margin-top: 16px;
  font-size: 14px;
  color: #666;
}

.status-bar {
  padding: 20px;
  text-align: center;
  color: white;
  position: relative;
  overflow: hidden;
}

.status-bar::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.2), transparent);
  transition: left 0.6s;
}

.status-bar:hover::before {
  left: 100%;
}

.status-text {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 4px;
}

.status-desc {
  font-size: 14px;
  opacity: 0.9;
  margin-top: 4px;
}
.status-bar.PENDING_CONFIRMATION { background-color: #ffaa00; }
.status-bar.CONFIRMED { background-color: #007aff; }
.status-bar.IN_PROGRESS { background-color: #4cd964; }
.status-bar.AWAITING_RETURN { background-color: #ff9500; }
.status-bar.COMPLETED { background-color: #34c759; }
.status-bar.CANCELLED { background-color: #999; }
.status-bar.DISPUTED { background-color: #ff3b30; }

.card {
  background: white;
  margin: 12px;
  padding: 16px;
  border-radius: 8px;
}
.row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid #f5f5f5;
}
.row:last-child {
  border-bottom: none;
}
.price { color: #007aff; font-weight: bold; }
.deposit { color: #666; }

.user-row {
  display: flex;
  align-items: center;
  padding: 8px 0;
  cursor: pointer;
}
.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  margin-right: 12px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 16px;
  color: #333;
}

.timeline {
  position: relative;
  padding-left: 20px;
}

.timeline::before {
  content: '';
  position: absolute;
  left: 7px;
  top: 0;
  bottom: 0;
  width: 2px;
  background-color: #e8e8e8;
}

.timeline-item {
  position: relative;
  margin-bottom: 20px;
  padding-left: 20px;
}

.timeline-item:last-child {
  margin-bottom: 0;
}

.timeline-dot {
  position: absolute;
  left: -10px;
  top: 2px;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background-color: #e8e8e8;
  border: 2px solid white;
  box-shadow: 0 0 0 2px #e8e8e8;
}

.timeline-item.active .timeline-dot {
  background-color: #1989fa;
  box-shadow: 0 0 0 2px rgba(25, 137, 250, 0.2);
}

.timeline-content {
  background-color: #f9f9f9;
  padding: 12px;
  border-radius: 8px;
  position: relative;
}

.timeline-item.active .timeline-content {
  background-color: #e8f3ff;
  border: 1px solid #d6e8ff;
}

.timeline-title {
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 4px;
  color: #333;
}

.timeline-time {
  font-size: 12px;
  color: #999;
}

.timeline-reason {
  font-size: 12px;
  color: #666;
  margin-top: 4px;
  padding-top: 4px;
  border-top: 1px solid #e8e8e8;
}

.action-buttons {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 12px;
  background: white;
  border-top: 1px solid #eee;
}
</style>