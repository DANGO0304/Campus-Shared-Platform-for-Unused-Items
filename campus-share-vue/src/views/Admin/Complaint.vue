<template>
  <div class="complaint">
    <!-- 顶部导航栏 -->
    <TopNav title="举报处理" @click-left="goBack" />
    <van-tabs v-model:active="currentStatus" @change="handleStatusChange">
      <van-tab title="全部" name="ALL" />
      <van-tab title="待处理" name="PENDING" />
      <van-tab title="处理中" name="PROCESSING" />
      <van-tab title="已处理" name="HANDLED" />
      <van-tab title="已驳回" name="REJECTED" />
    </van-tabs>

    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list v-model:loading="loading" :finished="finished" finished-text="没有更多了" @load="onLoad">
        <van-cell v-for="item in list" :key="item.id" :title="`举报类型：${getTypeText(item.complaintType)}`"
          :label="item.description" @click="showHandleDialog(item)">
          <template #extra>
            <van-tag :type="getStatusTag(item.status)">{{ getStatusText(item.status) }}</van-tag>
          </template>
        </van-cell>
      </van-list>
    </van-pull-refresh>

    <van-dialog v-model:show="dialogVisible" title="处理举报" show-cancel-button @confirm="handleComplaint">
      <van-form @submit="handleComplaint">
        <van-field v-model="handlingResult" name="处理结果" label="处理结果" placeholder="请输入处理结果"
          :rules="[{ required: true, message: '请填写处理结果' }]" />
        <van-field name="处罚类型" label="处罚类型">
          <template #input>
            <van-radio-group v-model="punishmentType">
              <van-radio name="WARNING">警告</van-radio>
              <van-radio name="DEDUCTION">扣除信用分</van-radio>
              <van-radio name="FREEZE">账户冻结</van-radio>
              <van-radio name="BAN">永久封禁</van-radio>
            </van-radio-group>
          </template>
        </van-field>
        <van-field v-if="punishmentType === 'DEDUCTION'" v-model="deductionPoints" type="number" label="扣除分数"
          placeholder="请输入扣除分数" />
        <van-field v-if="punishmentType === 'FREEZE'" v-model="freezeDays" type="number" label="冻结天数"
          placeholder="请输入冻结天数" />
      </van-form>
    </van-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { showToast } from 'vant'
import { useRouter } from 'vue-router'
import TopNav from '@/components/TopNav.vue'
import { adminGetComplaints, adminHandleComplaint } from '@/api/admin'

const router = useRouter()

const currentStatus = ref('ALL')
const list = ref<any[]>([])
const page = ref(1)
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)

const dialogVisible = ref(false)
const currentComplaint = ref<any>(null)
const handlingResult = ref('')
const punishmentType = ref('')
const deductionPoints = ref<number>()
const freezeDays = ref<number>()

const loadComplaints = async (reset = false) => {
  if (reset) {
    page.value = 1
    finished.value = false
    list.value = []
  }
  if (finished.value) return
  loading.value = true
  try {
    const params: any = {
      page: page.value,
      size: 10
    }
    if (currentStatus.value !== 'ALL') {
      params.status = currentStatus.value
    }
    const data = await adminGetComplaints(params)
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

const goBack = () => router.back()

const handleStatusChange = () => loadComplaints(true)
const onLoad = () => loadComplaints()
const onRefresh = async () => {
  await loadComplaints(true)
  refreshing.value = false
}

const getTypeText = (type: string) => {
  const map: Record<string, string> = {
    FRAUD: '欺诈',
    ITEM_MISMATCH: '物品不符',
    BREACH_OF_CONTRACT: '违约',
    HARASSMENT: '骚扰',
    OTHER: '其他'
  }
  return map[type] || type
}
const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    PENDING: '待处理',
    PROCESSING: '处理中',
    HANDLED: '已处理',
    REJECTED: '已驳回'
  }
  return map[status] || status
}
const getStatusTag = (status: string) => {
  const map: Record<string, 'primary' | 'success' | 'warning' | 'danger' | 'default'> = {
    PENDING: 'warning',
    PROCESSING: 'primary',
    HANDLED: 'success',
    REJECTED: 'danger'
  }
  return map[status] || 'default'
}

const showHandleDialog = (complaint: any) => {
  currentComplaint.value = complaint
  handlingResult.value = ''
  punishmentType.value = ''
  deductionPoints.value = undefined
  freezeDays.value = undefined
  dialogVisible.value = true
}

const handleComplaint = async () => {
  if (!handlingResult.value) return
  const payload: any = {
    complaintId: currentComplaint.value.id,
    handlingResult: handlingResult.value
  }
  if (punishmentType.value) {
    payload.punishmentType = punishmentType.value
    if (punishmentType.value === 'DEDUCTION') payload.deductionPoints = deductionPoints.value
    if (punishmentType.value === 'FREEZE') payload.freezeDays = freezeDays.value
  }
  await adminHandleComplaint(payload)
  showToast('处理成功')
  dialogVisible.value = false
  loadComplaints(true)
}
</script>

<style scoped>
.complaint {
  background-color: #f5f5f5;
  min-height: 100vh;
}
</style>