<template>
  <div class="register">
    <!-- 顶部导航栏 -->
    <TopNav title="注册" @click-left="goLogin" />
    
    <div class="register-header">
      <h1>校园共享平台</h1>
      <p>创建新账号</p>
    </div>
    <van-form @submit="handleRegister" class="register-form">
      <van-field
        v-model="form.username"
        name="用户名"
        label="用户名"
        placeholder="4-20位字母数字"
        :rules="[
          { required: true, message: '请填写用户名' },
          { validator: (value) => value.length >= 4 || '用户名至少4个字符' },
          { validator: (value) => value.length <= 20 || '用户名最多20个字符' },
          { pattern: /^[a-zA-Z0-9]+$/, message: '用户名只能包含字母和数字' }
        ]"
        clearable
        autocomplete="username"
      />
      <van-field
        v-model="form.password"
        type="password"
        name="密码"
        label="密码"
        placeholder="6-20位字母数字组合"
        :rules="[
          { required: true, message: '请填写密码' },
          { validator: (value) => value.length >= 6 || '密码至少6个字符' },
          { validator: (value) => value.length <= 20 || '密码最多20个字符' },
          { pattern: /^[a-zA-Z0-9]+$/, message: '密码只能包含字母和数字' }
        ]"
        clearable
        show-password
        autocomplete="new-password"
      />
      <van-field
        v-model="form.studentId"
        name="学号"
        label="学号"
        placeholder="请输入学号"
        :rules="[
          { required: true, message: '请填写学号' },
          { pattern: /^\d+$/, message: '学号只能包含数字' }
        ]"
        clearable
      />
      <van-field
        v-model="form.nickname"
        name="昵称"
        label="昵称"
        placeholder="请输入昵称"
        :rules="[
          { required: true, message: '请填写昵称' },
          { validator: (value) => value.length >= 2 || '昵称至少2个字符' },
          { validator: (value) => value.length <= 20 || '昵称最多20个字符' }
        ]"
        clearable
      />
      <van-field
        v-model="form.phone"
        name="手机号"
        label="手机号"
        placeholder="选填"
        :rules="[
          { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号' }
        ]"
        clearable
        autocomplete="tel"
      />
      <van-field
        v-model="form.email"
        name="邮箱"
        label="邮箱"
        placeholder="选填"
        :rules="[
          { pattern: /^[^\s@]+@[^\s@]+\.[^\s@]+$/, message: '请输入正确的邮箱地址' }
        ]"
        clearable
        autocomplete="email"
      />
      <van-field
        v-model="form.college"
        name="学院"
        label="学院"
        placeholder="选填"
        clearable
      />
      <van-field
        v-model="form.major"
        name="专业"
        label="专业"
        placeholder="选填"
        clearable
      />
      <div class="register-button">
        <van-button 
          round 
          block 
          type="primary" 
          native-type="submit" 
          :loading="loading"
          :disabled="loading"
        >
          注册
        </van-button>
      </div>
    </van-form>
    <div class="login-link" @click="goLogin">已有账号？立即登录</div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { register } from '@/api/auth'
import { useUserStore } from '@/store/user'
import TopNav from '@/components/TopNav.vue'

const router = useRouter()
const userStore = useUserStore()
const form = ref({
  username: '',
  password: '',
  studentId: '',
  nickname: '',
  phone: '',
  email: '',
  college: '',
  major: ''
})
const loading = ref(false)

const handleRegister = async () => {
  loading.value = true
  try {
    const data = await register(form.value)
    userStore.setToken(data.token)
    userStore.setUserInfo({
      id: data.userId,
      username: data.username,
      nickname: data.nickname,
      role: data.roles.includes('ROLE_ADMIN') ? 2 : 1
    })
    showToast({ message: '注册成功', type: 'success' })
    router.push('/')
  } catch (error) {
    // 错误处理已在API服务中完成
  } finally {
    loading.value = false
  }
}

const goLogin = () => router.push('/login')
</script>

<style scoped>
.register {
  min-height: 100vh;
  padding: 20px 20px 20px;
  padding-top: 80px; /* 为顶部导航栏留出空间 */
  background-color: var(--background-light);
  display: flex;
  flex-direction: column;
}

.register-header {
  text-align: center;
  margin-bottom: 32px;
}

.register-header h1 {
  font-size: 28px;
  font-weight: 600;
  color: var(--primary-color);
  margin-bottom: 8px;
}

.register-header p {
  font-size: 16px;
  color: var(--text-secondary);
}

.register-form {
  background-color: var(--background-white);
  padding: 24px;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  margin-bottom: 24px;
  overflow-y: auto;
  max-height: calc(100vh - 200px);
}

.register-button {
  margin-top: 24px;
}

.login-link {
  text-align: center;
  color: var(--primary-color);
  font-size: 14px;
  cursor: pointer;
  transition: color 0.3s ease;
}

.login-link:hover {
  color: var(--primary-dark);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .register {
    padding: 20px 16px;
  }
  
  .register-header {
    margin-bottom: 24px;
  }
  
  .register-header h1 {
    font-size: 24px;
  }
  
  .register-form {
    padding: 20px;
    max-height: calc(100vh - 180px);
  }
}
</style>