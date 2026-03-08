<template>
  <div class="app">
    <!-- 路由过渡效果 -->
    <router-view v-slot="{ Component }">
      <transition name="page" mode="out-in">
        <component :is="Component" />
      </transition>
    </router-view>
    
    <!-- 底部导航栏 -->
    <BottomNav v-if="showBottomNav" />
    
    <!-- 全局加载状态 -->
    <van-overlay v-model:show="globalLoading" lock-scroll z-index="9999">
      <div class="loading-container">
        <van-loading type="spinner" color="#1989fa" size="40px" />
        <p class="loading-text">{{ loadingText }}</p>
      </div>
    </van-overlay>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, onMounted, getCurrentInstance, provide } from 'vue'
import { useRoute } from 'vue-router'
import { showToast } from 'vant'
import BottomNav from './components/BottomNav.vue'

const route = useRoute()
const globalLoading = ref(false)
const loadingText = ref('加载中...')

// 计算是否显示底部导航栏
const showBottomNav = computed(() => {
  // 不需要显示底部导航栏的页面
  const hiddenPages = [
    '/login',
    '/register',
    '/forget-password',
    '/item/publish',
    '/item/edit',
    '/order/create',
    '/order/evaluate',
    '/admin',
    '/chat'
  ]
  
  // 检查当前路由是否在隐藏列表中
  return !hiddenPages.some(page => route.path.startsWith(page))
})

// 全局加载状态管理
const setGlobalLoading = (loading: boolean, text: string = '加载中...') => {
  globalLoading.value = loading
  loadingText.value = text
}

// 提供全局方法
provide('setGlobalLoading', setGlobalLoading)

// 全局错误处理
const handleGlobalError = (error: any, _instance: any, info: string) => {
  // 过滤掉浏览器扩展引起的错误
  if (error?.message?.includes('websiteDomains') || error?.message?.includes('message port closed')) {
    return
  }
  
  console.error('全局错误:', error)
  console.error('错误信息:', info)
  
  // 显示错误提示
  showToast({
    message: error.message || '系统错误，请稍后重试',
    type: 'fail',
    duration: 3000
  })
  
  // 隐藏全局加载状态
  setGlobalLoading(false)
}

onMounted(() => {
  // 设置全局错误处理器
  const appInstance = getCurrentInstance()
  if (appInstance?.appContext?.app) {
    appInstance.appContext.app.config.errorHandler = handleGlobalError
  }
  
  // 捕获未处理的Promise拒绝
  window.addEventListener('unhandledrejection', (event) => {
    console.error('未处理的Promise拒绝:', event.reason)
    showToast({
      message: event.reason?.message || '操作失败，请稍后重试',
      type: 'fail',
      duration: 3000
    })
    setGlobalLoading(false)
  })
  
  // 捕获全局错误
  window.addEventListener('error', (event) => {
    // 过滤掉浏览器扩展引起的错误
    if (event.error?.message?.includes('websiteDomains') || event.error?.message?.includes('message port closed')) {
      return
    }
    
    console.error('全局错误:', event.error)
    showToast({
      message: event.error?.message || '系统错误，请刷新页面重试',
      type: 'fail',
      duration: 3000
    })
    setGlobalLoading(false)
  })
  
  // 监听路由变化，重置加载状态
  window.addEventListener('popstate', () => {
    setGlobalLoading(false)
  })
})
</script>

<style>
/* 全局CSS变量 */
:root {
  --primary-color: #1989fa;
  --primary-light: #e8f3ff;
  --primary-dark: #0066cc;
  --danger-color: #ff4d4f;
  --success-color: #52c41a;
  --warning-color: #faad14;
  --text-primary: #333333;
  --text-secondary: #666666;
  --text-tertiary: #999999;
  --background-white: #ffffff;
  --background-light: #f5f5f5;
  --border-color: #e8e8e8;
}

* {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

body {
  margin: 0;
  padding: 0;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
  background-color: var(--background-light);
  color: var(--text-primary);
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

.app {
  min-height: 100vh;
  padding-bottom: 60px; /* 为底部导航栏留出空间 */
}

/* 路由过渡动画 */
.page-enter-active,
.page-leave-active {
  transition: all 0.3s ease;
}

.page-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

.page-leave-to {
  opacity: 0;
  transform: translateY(-20px);
}

/* 全局加载状态 */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
}

.loading-text {
  margin-top: 16px;
  font-size: 14px;
  color: var(--text-secondary);
}

/* 适配底部安全区域 */
@media (max-height: 667px) {
  .app {
    padding-bottom: calc(60px + env(safe-area-inset-bottom, 0));
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  body {
    font-size: 14px;
  }
}
</style>