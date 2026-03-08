<template>
  <div class="change-password">
      <TopNav title="修改密码" @click-left="goBack" />
    <van-form @submit="handleSubmit">
      <van-field
        v-model="form.oldPassword"
        type="password"
        name="旧密码"
        label="旧密码"
        placeholder="请输入旧密码"
        :rules="[{ required: true, message: '请填写旧密码' }]"
      />
      <van-field
        v-model="form.newPassword"
        type="password"
        name="新密码"
        label="新密码"
        placeholder="6-20位字母数字组合"
        :rules="[
          { required: true, message: '请填写新密码' },
          { pattern: /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{6,20}$/, message: '密码必须包含字母和数字' }
        ]"
      />
      <van-field
        v-model="form.confirmPassword"
        type="password"
        name="确认新密码"
        label="确认新密码"
        placeholder="请再次输入新密码"
        :rules="[
          { required: true, message: '请再次输入新密码' },
          { validator: (val) => val === form.newPassword, message: '两次密码不一致' }
        ]"
      />
      <div style="margin: 16px;">
        <van-button round block type="primary" native-type="submit" :loading="loading">
          确认修改
        </van-button>
      </div>
    </van-form>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { changePassword } from '@/api/user'
import TopNav from '@/components/TopNav.vue'

const router = useRouter()
const goBack = () => router.back()

const form = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})
const loading = ref(false)

const handleSubmit = async () => {
  loading.value = true
  try {
    await changePassword({
      oldPassword: form.value.oldPassword,
      newPassword: form.value.newPassword
    })
    showToast({ message: '密码修改成功', type: 'success' })
    setTimeout(() => router.back(), 1500)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.change-password {
  padding: 20px;
}
</style>