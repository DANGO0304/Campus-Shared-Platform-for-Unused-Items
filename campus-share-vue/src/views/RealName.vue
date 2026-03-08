<template>
  <div class="realname">
    <!-- 顶部导航栏 -->
    <TopNav title="实名认证" @click-left="goBack" />
    <div v-if="authStatus === 1" class="success">
      <van-icon name="checked" size="48" color="#4cd964" />
      <p>已实名认证</p>
      <p>姓名：{{ authInfo.realName }}</p>
      <p>身份证：{{ maskIdCard(authInfo.idCardNumber) }}</p>
    </div>

    <div v-else-if="authStatus === 0" class="pending">
      <van-icon name="pending" size="48" color="#ffaa00" />
      <p>认证审核中，请耐心等待</p>
    </div>

    <div v-else-if="authStatus === 2" class="rejected">
      <van-icon name="fail" size="48" color="#ff3b30" />
      <p>认证被拒绝</p>
      <p>原因：{{ authInfo.rejectReason }}</p>
      <van-button type="primary" @click="resetForm">重新提交</van-button>
    </div>

    <van-form v-else @submit="handleSubmit">
      <van-field
        v-model="form.realName"
        name="真实姓名"
        label="真实姓名"
        placeholder="与身份证一致"
        :rules="[{ required: true, message: '请填写真实姓名' }]"
      />
      <van-field
        v-model="form.idCardNumber"
        name="身份证号"
        label="身份证号"
        placeholder="18位身份证号"
        :rules="[{ required: true, message: '请填写身份证号' }]"
      />
      <div style="margin: 16px;">
        <van-button round block type="primary" native-type="submit" :loading="submitting">
          提交认证
        </van-button>
      </div>
    </van-form>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getUserRealNameAuthStatus, submitRealNameAuth } from '@/api/user'
import TopNav from '@/components/TopNav.vue'

const router = useRouter()
const goBack = () => router.back()

const authStatus = ref<number>(-1)
const authInfo = ref<any>({})
const form = ref({
  realName: '',
  idCardNumber: ''
})
const submitting = ref(false)

onMounted(async () => {
  try {
    const data = await getUserRealNameAuthStatus()
    authStatus.value = data.status
    authInfo.value = data
    if (data.status === 1 || data.status === 2) {
      form.value.realName = data.realName || ''
      form.value.idCardNumber = data.idCardNumber || ''
    }
  } catch (error) {
    // 未提交过认证或请求失败
  }
})

const resetForm = () => {
  authStatus.value = -1
  form.value = { realName: '', idCardNumber: '' }
}

const handleSubmit = async () => {
  submitting.value = true
  try {
    await submitRealNameAuth({
      realName: form.value.realName,
      idCardNumber: form.value.idCardNumber
    })
    showToast({ message: '提交成功，等待审核', type: 'success' })
    authStatus.value = 0
  } finally {
    submitting.value = false
  }
}

const maskIdCard = (idCard: string) => {
  if (!idCard) return ''
  return idCard.substring(0, 6) + '********' + idCard.substring(14)
}
</script>

<style scoped>
.realname {
  padding: 20px;
}
.success, .pending, .rejected {
  display: flex;
  flex-direction: column;
  align-items: center;
  background: white;
  padding: 32px;
  border-radius: 8px;
}
.success p, .pending p, .rejected p {
  margin: 8px 0;
}
</style>