<template>
  <div class="transactions">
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
          :title="getTypeText(item.type)"
          :label="`${item.notes || ''} ${formatTime(item.createTime)}`"
          :value="formatAmount(item)"
          :class="isExpense(item) ? 'expense' : 'income'"
          @click="goOrderDetail(item.relatedOrderId)"
        />
      </van-list>
    </van-pull-refresh>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getTransactions } from '@/api/account'
import { formatDateTime } from '@/utils/date'

const router = useRouter()
const list = ref<any[]>([])
const page = ref(1)
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)

const loadData = async (reset = false) => {
  if (reset) {
    page.value = 1
    finished.value = false
    list.value = []
  }
  if (finished.value) return
  loading.value = true
  try {
    const pageData = await getTransactions({ page: page.value, size: 10 })
    if (reset) {
      list.value = pageData.records
    } else {
      list.value.push(...pageData.records)
    }
    page.value++
    if (page.value > pageData.pages) finished.value = true
  } catch (error) {
    showToast('加载失败')
  } finally {
    loading.value = false
  }
}

const onLoad = () => loadData()
const onRefresh = async () => {
  await loadData(true)
  refreshing.value = false
}

const formatTime = (time: string) => formatDateTime(time, 'YYYY-MM-DD HH:mm')

const getTypeText = (type: string) => {
  const map: Record<string, string> = {
    RECHARGE: '充值',
    WITHDRAW: '提现',
    RENTAL_PAYMENT: '租金支付',
    DEPOSIT_FREEZE: '押金冻结',
    DEPOSIT_UNFREEZE: '押金解冻',
    COMPENSATION: '赔偿',
    REFUND: '退款'
  }
  return map[type] || type
}

const isIncome = (item: any) => {
  const incomeTypes = ['RECHARGE', 'DEPOSIT_UNFREEZE', 'REFUND']
  return incomeTypes.includes(item.type)
}
const isExpense = (item: any) => {
  const expenseTypes = ['WITHDRAW', 'RENTAL_PAYMENT', 'DEPOSIT_FREEZE', 'COMPENSATION']
  return expenseTypes.includes(item.type)
}
const formatAmount = (item: any) => {
  const prefix = isIncome(item) ? '+' : '-'
  return `${prefix}¥${item.amount.toFixed(2)}`
}
const goOrderDetail = (orderId: number) => {
  if (orderId) router.push(`/order/${orderId}`)
}
</script>

<style scoped>
.transactions {
  background-color: #f5f5f5;
  min-height: 100vh;
}
.income {
  color: #4cd964;
}
.expense {
  color: #dd524d;
}
</style>