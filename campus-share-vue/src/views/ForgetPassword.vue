<template>
  <div class="forget-password">
    <div class="tip">请输入您的学号，我们将重置您的密码为默认密码（123456）</div>
    <van-form @submit="handleReset">
      <van-field
        v-model="form.studentId"
        name="学号"
        label="学号"
        placeholder="请输入学号"
        :rules="[{ required: true, message: '请填写学号' }]"
      />
      <div style="margin: 16px;">
        <van-button round block type="primary" native-type="submit" :loading="loading">
          重置密码
        </van-button>
      </div>
    </van-form>
    <div class="login-link" @click="goLogin">返回登录</div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { showDialog } from 'vant'
import { forgotPassword } from '@/api/auth'

const router = useRouter()
const form = ref({ studentId: '' })
const loading = ref(false)

const handleReset = async () => {
  loading.value = true
  try {
    await forgotPassword({ studentId: form.value.studentId })
    showDialog({
      title: '提示',
      message: '密码已重置为123456，请重新登录',
    }).then(() => {
      router.push('/login')
    })
  } finally {
    loading.value = false
  }
}

const goLogin = () => router.push('/login')
</script>

<style scoped>
.forget-password {
  padding: 20px;
}
.tip {
  background-color: #f8f8f8;
  padding: 12px;
  border-radius: 8px;
  margin-bottom: 20px;
  font-size: 14px;
  color: #666;
}
.login-link {
  text-align: center;
  margin-top: 16px;
  color: #007aff;
  font-size: 14px;
  cursor: pointer;
}
</style>