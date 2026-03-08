<template>
  <div class="settings">
    <!-- 顶部导航栏 -->
    <TopNav title="设置" @click-left="goBack" />
    <van-cell-group inset>
      <van-cell title="修改密码" is-link @click="goChangePassword" />
      <van-cell title="关于我们" is-link @click="showAbout" />
      <van-cell title="清除缓存" is-link @click="clearCache">
        <template #value>
          <span class="cache-size">{{ cacheSize }}</span>
        </template>
      </van-cell>
    </van-cell-group>

    <div style="margin: 24px 16px;">
      <van-button round block type="danger" @click="logout">退出登录</van-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { showDialog, showToast } from 'vant'
import { useUserStore } from '@/store/user'
import TopNav from '@/components/TopNav.vue'

const router = useRouter()
const goBack = () => router.back()
const userStore = useUserStore()
const cacheSize = ref('0KB')

const goChangePassword = () => router.push('/change-password')

const showAbout = () => {
  showDialog({
    title: '关于',
    message: '校园闲置物品共享平台\n广东理工学院毕业设计\n版本 1.0.0'
  })
}

const clearCache = () => {
  showDialog({
    title: '提示',
    message: '确定清除缓存吗？',
    showCancelButton: true
  }).then(() => {
    // 这里可以清除localStorage等，但保留登录信息
    localStorage.clear()
    userStore.logout() // 可能需要重新登录
    cacheSize.value = '0KB'
    showToast('已清除')
  }).catch(() => {})
}

const logout = () => {
  showDialog({
    title: '提示',
    message: '确定退出登录吗？',
    showCancelButton: true
  }).then(() => {
    userStore.logout()
    router.push('/login')
  }).catch(() => {})
}
</script>

<style scoped>
.settings {
  padding: 16px;
}
.cache-size {
  color: #999;
  font-size: 14px;
}
</style>