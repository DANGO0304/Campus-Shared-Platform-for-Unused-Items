<template>
  <div class="login">
    <div class="login-header">
      <h1>校园共享平台</h1>
      <p>欢迎回来</p>
    </div>
    <van-form @submit="handleLogin" class="login-form">
      <van-field
        v-model="form.username"
        name="用户名"
        label="用户名"
        placeholder="请输入用户名"
        :rules="[
          { required: true, message: '请填写用户名' },
          { validator: (val: string) => val.length >= 4, message: '用户名至少4个字符' }
        ]"
        clearable
        autocomplete="username"
      />
      <van-field
        v-model="form.password"
        type="password"
        name="密码"
        label="密码"
        placeholder="请输入密码"
        :rules="[
          { required: true, message: '请填写密码' },
          { validator: (val: string) => val.length >= 6, message: '密码至少6个字符' }
        ]"
        clearable
        show-password
        autocomplete="current-password"
      />
      <div class="form-actions">
        <van-checkbox v-model="form.remember">记住我</van-checkbox>
      </div>
      <div class="login-button">
        <van-button 
          round 
          block 
          type="primary" 
          native-type="submit" 
          :loading="loading"
          :disabled="loading"
        >
          登录
        </van-button>
      </div>
    </van-form>
    <div class="links">
      <span @click="goRegister">没有账号？立即注册</span>
      <span @click="goForget">忘记密码？</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { login } from '@/api/auth'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const form = ref({ 
  username: '', 
  password: '',
  remember: false
})
const loading = ref(false)

const handleLogin = async () => {
  loading.value = true
  try {
    console.log('开始登录...')
    const { username, password } = form.value
    console.log('登录参数:', { username, password })
    const data = await login({ username, password })
    console.log('登录响应:', data)
    
    userStore.setToken(data.token)
    console.log('Token已保存')
    userStore.setUserInfo({
      id: data.userId,
      username: data.username,
      nickname: data.nickname,
      role: data.roles.includes('ROLE_ADMIN') ? 2 : 1
    })
    console.log('用户信息已保存')
    
    // 保存登录状态
    if (form.value.remember) {
      localStorage.setItem('username', form.value.username)
      console.log('用户名已保存到本地存储')
    } else {
      localStorage.removeItem('username')
      console.log('用户名已从本地存储移除')
    }
    
    console.log('显示登录成功提示')
    showToast({ message: '登录成功', type: 'success' })
    console.log('跳转到首页')
    router.push({ name: 'Home' })
  } catch (error) {
    console.error('登录失败:', error)
    // 错误处理已在API服务中完成
  } finally {
    loading.value = false
    console.log('登录流程结束')
  }
}

const goRegister = () => router.push({ name: 'Register' })
const goForget = () => router.push({ name: 'ForgetPassword' })

// 加载保存的用户名
onMounted(() => {
  const savedUsername = localStorage.getItem('username')
  if (savedUsername) {
    form.value.username = savedUsername
    form.value.remember = true
  }
})
</script>

<style scoped>
.login {
  min-height: 100vh;
  padding: 40px 20px 20px;
  background-color: var(--background-light);
  display: flex;
  flex-direction: column;
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.login-header h1 {
  font-size: 28px;
  font-weight: 600;
  color: var(--primary-color);
  margin-bottom: 8px;
}

.login-header p {
  font-size: 16px;
  color: var(--text-secondary);
}

.login-form {
  background-color: var(--background-white);
  padding: 24px;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  margin-bottom: 24px;
}

.form-actions {
  margin: 16px 0;
}

.login-button {
  margin-top: 24px;
}

.links {
  display: flex;
  justify-content: space-between;
  padding: 0 16px;
  color: var(--primary-color);
  font-size: 14px;
  cursor: pointer;
}

.links span {
  transition: color 0.3s ease;
}

.links span:hover {
  color: var(--primary-dark);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login {
    padding: 20px 16px;
  }
  
  .login-header {
    margin-bottom: 32px;
  }
  
  .login-header h1 {
    font-size: 24px;
  }
  
  .login-form {
    padding: 20px;
  }
}
</style>