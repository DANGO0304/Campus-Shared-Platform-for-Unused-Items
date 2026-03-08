<template>
  <div class="set-pay-password">
    <van-form @submit="handleSubmit">
      <!-- 旧密码字段（仅当已设置支付密码时显示） -->
      <van-field
        v-if="hasPayPassword"
        v-model="oldPassword"
        type="password"
        name="旧密码"
        label="旧密码"
        placeholder="请输入旧支付密码"
        :rules="[
          { required: true, message: '请填写旧支付密码' }
        ]"
      />
      
      <!-- 新密码字段 -->
      <van-field
        v-model="password"
        type="password"
        name="支付密码"
        :label="hasPayPassword ? '新密码' : '支付密码'"
        placeholder="6-20位数字或字母"
        :rules="[
          { required: true, message: '请填写支付密码' },
          { pattern: /^[a-zA-Z0-9]{6,20}$/, message: '密码必须为6-20位字母或数字' }
        ]"
      />
      
      <!-- 确认密码字段 -->
      <van-field
        v-model="confirmPassword"
        type="password"
        name="确认密码"
        label="确认密码"
        placeholder="请再次输入密码"
        :rules="[
          { required: true, message: '请再次输入密码' },
          { validator: (val) => val === password, message: '两次密码不一致' }
        ]"
      />
      
      <div style="margin: 16px;">
        <van-button round block type="primary" native-type="submit" :loading="submitting">
          {{ hasPayPassword ? '修改密码' : '设置密码' }}
        </van-button>
      </div>
    </van-form>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { setPayPassword, changePayPassword, getAccountDetail } from '@/api/account'

const router = useRouter()
const oldPassword = ref('')
const password = ref('')
const confirmPassword = ref('')
const hasPayPassword = ref(false)
const submitting = ref(false)

// 加载账户信息，判断是否已设置支付密码
onMounted(async () => {
  try {
    const accountDetail = await getAccountDetail()
    hasPayPassword.value = accountDetail.hasPayPassword || false
  } catch (error) {
    showToast('加载账户信息失败')
  }
})

const handleSubmit = async () => {
  submitting.value = true
  try {
    if (hasPayPassword.value) {
      // 修改已有支付密码
      await changePayPassword({
        payPassword: password.value,
        oldPayPassword: oldPassword.value
      })
      showToast({ message: '修改成功', type: 'success' })
    } else {
      // 首次设置支付密码
      await setPayPassword({
        payPassword: password.value
      })
      showToast({ message: '设置成功', type: 'success' })
    }
    setTimeout(() => router.back(), 1500)
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.set-pay-password {
  padding: 20px;
}
</style>