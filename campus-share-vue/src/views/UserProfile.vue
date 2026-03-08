<template>
  <div class="profile">
    <!-- 顶部导航栏 -->
    <div class="nav-bar">
      <van-icon name="arrow-left" @click="goBack" />
      <div class="nav-title">个人资料</div>
      <div class="nav-right">
        <van-button size="small" type="primary" @click="handleSubmit" :loading="loading">保存</van-button>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loadingData" class="loading-container">
      <van-loading type="spinner" color="#1989fa" />
      <p>加载中...</p>
    </div>

    <!-- 错误状态 -->
    <div v-else-if="error" class="error-container">
      <van-empty description="加载失败" />
      <van-button type="primary" @click="loadUserInfo">重试</van-button>
    </div>

    <!-- 个人资料表单 -->
    <div v-else>
      <!-- 头像上传 -->
      <div class="avatar-section" @click="chooseAvatar">
        <img
          :src="avatarPreview || (getImageUrl(form.avatarUrl) || '/static/default-avatar.png')"
          class="avatar"
          alt="用户头像"
        />
        <span class="change">点击更换头像</span>
        <div v-if="avatarFile" class="avatar-tip">已选择新头像</div>
      </div>

      <van-form @submit="handleSubmit" class="profile-form">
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
        />
        <van-field
          v-model="form.phone"
          name="手机号"
          label="手机号"
          placeholder="请输入手机号"
          :rules="[
            { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号' }
          ]"
        />
        <van-field
          v-model="form.email"
          name="邮箱"
          label="邮箱"
          placeholder="请输入邮箱"
          :rules="[
            { pattern: /^[^\s@]+@[^\s@]+\.[^\s@]+$/, message: '请输入正确的邮箱地址' }
          ]"
        />
        <van-field
          v-model="form.college"
          name="学院"
          label="学院"
          placeholder="请输入学院"
        />
        <van-field
          v-model="form.major"
          name="专业"
          label="专业"
          placeholder="请输入专业"
        />
        <van-field
          v-model="form.grade"
          name="年级"
          label="年级"
          placeholder="请输入年级"
        />
      </van-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getCurrentUser } from '@/api/auth'
import { updateProfile } from '@/api/user'
import { useUserStore } from '@/store/user'
import { getImageUrl } from '@/utils/image'

const router = useRouter()
const userStore = useUserStore()

const form = ref({
  nickname: '',
  phone: '',
  email: '',
  college: '',
  major: '',
  grade: '',
  avatarUrl: ''
})
const avatarFile = ref<File>()
const avatarPreview = ref('')
const loading = ref(false)
const loadingData = ref(true)
const error = ref(false)

const loadUserInfo = async () => {
  loadingData.value = true
  error.value = false
  try {
    const user = await getCurrentUser()
    form.value = {
      nickname: user.nickname || '',
      phone: user.phone || '',
      email: user.email || '',
      college: user.college || '',
      major: user.major || '',
      grade: user.grade || '',
      avatarUrl: user.avatarUrl || ''
    }
  } catch (err) {
    error.value = true
    showToast('加载失败，请重试')
  } finally {
    loadingData.value = false
  }
}

const chooseAvatar = () => {
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = 'image/*'
  input.onchange = (e: any) => {
    const file = e.target.files[0]
    if (file) {
      // 检查文件大小
      if (file.size > 5 * 1024 * 1024) {
        showToast('头像文件不能超过5MB')
        return
      }
      avatarFile.value = file
      avatarPreview.value = URL.createObjectURL(file)
    }
  }
  input.click()
}

const handleSubmit = async () => {
  loading.value = true
  try {
    const data: any = { ...form.value }
    if (avatarFile.value) {
      data.avatar = avatarFile.value
    }
    const updated = await updateProfile(data)
    userStore.updateUserInfo(updated)
    showToast({ message: '保存成功', type: 'success' })
    router.back()
  } catch (err) {
    showToast('保存失败，请重试')
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.back()
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.profile {
  min-height: 100vh;
  background-color: #f5f5f5;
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
  width: 80px;
  text-align: right;
}

/* 加载状态 */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  gap: 16px;
}

/* 错误状态 */
.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  gap: 20px;
}

/* 头像部分 */
.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24px 0;
  background-color: white;
  margin-bottom: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.avatar-section:hover {
  background-color: #f9f9f9;
}

.avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;
  margin-bottom: 12px;
  border: 2px solid #e8e8e8;
}

.change {
  font-size: 14px;
  color: #1989fa;
  margin-bottom: 4px;
}

.avatar-tip {
  font-size: 12px;
  color: #666;
}

/* 表单部分 */
.profile-form {
  background-color: white;
  padding: 0 16px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .avatar {
    width: 80px;
    height: 80px;
  }
  
  .nav-bar {
    padding: 10px 16px;
  }
  
  .avatar-section {
    padding: 20px 0;
  }
}
</style>