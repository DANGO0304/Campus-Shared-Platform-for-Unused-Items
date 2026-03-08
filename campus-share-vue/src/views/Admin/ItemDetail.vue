<template>
  <div class="item-detail" v-if="item">
    <!-- 顶部导航栏 -->
    <TopNav title="物品详情" @click-left="goBack" />
    <van-swipe class="swiper" :autoplay="3000">
      <van-swipe-item v-for="(img, idx) in item.images" :key="idx">
        <img :src="getImageUrl(img)" class="swiper-image" />
      </van-swipe-item>
      <van-swipe-item v-if="!item.images?.length">
        <img src="/vite.svg" class="swiper-image" />
      </van-swipe-item>
    </van-swipe>

    <div class="info-card">
      <h2 class="title">{{ item.title }}</h2>
      <div class="price-row">
        <span class="price">¥{{ item.pricePerUnit }}/天</span>
        <span class="deposit">押金 ¥{{ item.deposit }}</span>
      </div>
      <div class="location">📍 {{ item.location }} ({{ item.campusArea }})</div>
      <div class="condition">📦 成色：{{ conditionText }}</div>
      <div class="description">{{ item.description }}</div>
    </div>

    <div class="owner-card">
      <img :src="item.owner?.avatarUrl || '/vite.svg'" class="avatar" />
      <div class="owner-info">
        <div class="nickname">{{ item.owner?.nickname }}</div>
        <div class="credit">信用分：{{ item.owner?.creditLevel }}</div>
      </div>
    </div>

    <div class="action-buttons" v-if="!item.isVerified">
      <van-button type="primary" block @click="handleVerify(true)">通过审核</van-button>
      <van-button type="danger" block @click="showRejectDialog = true">拒绝</van-button>
    </div>

    <van-dialog v-model:show="showRejectDialog" title="拒绝理由" show-cancel-button @confirm="handleVerify(false, rejectReason)">
      <van-field v-model="rejectReason" placeholder="请输入拒绝原因" />
    </van-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import TopNav from '@/components/TopNav.vue'
import { getItemDetail } from '@/api/item'
import { adminVerifyItem } from '@/api/admin'
import { getImageUrl } from '@/utils/image'

const router = useRouter()
const goBack = () => router.back()
const route = useRoute()
const itemId = Number(route.params.id)
const item = ref<any>(null)
const showRejectDialog = ref(false)
const rejectReason = ref('')

const conditionText = computed(() => {
  const map: Record<string, string> = {
    NEW: '全新', GOOD: '良好', FAIR: '一般', POOR: '较差'
  }
  return map[item.value?.conditionLevel] || item.value?.conditionLevel
})

const loadDetail = async () => {
  const res = await getItemDetail(itemId)
  item.value = res
}

const handleVerify = async (pass: boolean, reason?: string) => {
  try {
    await adminVerifyItem({
      itemId,
      pass,
      rejectReason: pass ? undefined : reason
    })
    showToast({ message: pass ? '已通过审核' : '已拒绝', type: 'success' })
    setTimeout(() => router.back(), 1500)
  } catch (error) {
    showToast('操作失败')
  }
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.item-detail {
  padding-bottom: 80px;
}
.swiper {
  height: 375px;
}
.swiper-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.info-card {
  background: white;
  margin: 12px;
  padding: 16px;
  border-radius: 8px;
}
.title {
  font-size: 20px;
  font-weight: bold;
  margin-bottom: 8px;
}
.price-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}
.price {
  font-size: 18px;
  color: #007aff;
}
.deposit {
  font-size: 14px;
  color: #666;
}
.location, .condition {
  font-size: 14px;
  color: #666;
  margin-bottom: 4px;
}
.description {
  font-size: 14px;
  color: #333;
  margin-top: 12px;
  line-height: 1.5;
}
.owner-card {
  background: white;
  margin: 12px;
  padding: 16px;
  border-radius: 8px;
  display: flex;
  align-items: center;
}
.avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  margin-right: 12px;
}
.owner-info {
  flex: 1;
}
.nickname {
  font-weight: bold;
  margin-bottom: 4px;
}
.credit {
  font-size: 12px;
  color: #666;
}
.action-buttons {
  margin: 12px;
  display: flex;
  gap: 8px;
}
.action-buttons .van-button {
  flex: 1;
}
</style>