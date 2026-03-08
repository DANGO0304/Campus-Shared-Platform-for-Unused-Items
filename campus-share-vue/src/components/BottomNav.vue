<template>
  <div class="bottom-nav-container">
    <van-tabbar v-model="active" route class="bottom-nav">
      <van-tabbar-item to="/" icon="home-o" text="首页" />
      <van-tabbar-item to="/orders" icon="orders-o" text="订单" />
      <van-tabbar-item to="/" icon="" text="" />
      <van-tabbar-item to="/messages" icon="chat-o" text="消息" />
      <van-tabbar-item to="/account" icon="user-o" text="我的" />
    </van-tabbar>
    <!-- 浮动发布按钮 -->
    <div class="fab-container" v-if="isLoggedIn">
      <van-button
        type="primary"
        round
        size="large"
        @click="goPublish"
        class="publish-fab"
      >
        <van-icon name="plus" />
      </van-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 使用ref属性存储active值
const active = ref('/')

// 监听路由变化更新active值
watch(() => route.path, (newPath) => {
  const pathParts = newPath.split('/').filter(Boolean)
  active.value = pathParts.length > 0 ? `/${pathParts[0]}` : '/'
}, { immediate: true })

const isLoggedIn = computed(() => userStore.isLoggedIn)

const goPublish = () => {
  router.push('/item/publish')
}
</script>

<style scoped>
.bottom-nav-container {
  position: relative;
}

.bottom-nav {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 100;
  background-color: var(--background-white);
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

/* 适配底部安全区域 */
.bottom-nav {
  padding-bottom: env(safe-area-inset-bottom, 0);
  height: calc(50px + env(safe-area-inset-bottom, 0));
}

/* 响应式设计 */
@media (max-width: 768px) {
  .bottom-nav {
    height: calc(56px + env(safe-area-inset-bottom, 0));
  }
}

/* 自定义图标颜色 */
:deep(.van-tabbar-item--active) {
  color: var(--primary-color) !important;
}

:deep(.van-tabbar-item__icon) {
  font-size: 22px;
}

:deep(.van-tabbar-item__text) {
  font-size: 12px;
  margin-top: 2px;
}

:deep(.van-tabbar-item:nth-child(3)) {
  pointer-events: none;
}

/* 浮动发布按钮 */
.fab-container {
  position: fixed;
  bottom: calc(30px + env(safe-area-inset-bottom, 0));
  left: 50%;
  transform: translateX(-50%);
  z-index: 101;
}

.publish-fab {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  background-color: var(--primary-color);
  border: none;
}

.publish-fab:active {
  transform: scale(0.95);
}
</style>