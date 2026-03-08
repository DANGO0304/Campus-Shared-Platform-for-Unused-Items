<template>
  <div class="credit">
    <!-- 顶部导航栏 -->
    <TopNav title="信用等级" @click-left="goBack" />
    <div class="credit-card">
      <div class="score-circle">
        <span class="score">{{ credit.currentScore || 0 }}</span>
        <span class="max">/100</span>
      </div>
      <div class="level" :class="levelClass">{{ creditLevelText }}</div>
    </div>

    <van-cell-group inset>
      <van-cell title="完成订单" :value="credit.totalCompletedOrders || 0" />
      <van-cell title="好评" :value="credit.positiveReviews || 0" />
      <van-cell title="中评" :value="credit.neutralReviews || 0" />
      <van-cell title="差评" :value="credit.negativeReviews || 0" />
      <van-cell title="逾期次数" :value="credit.lateReturns || 0" />
      <van-cell title="被投诉次数" :value="credit.complaintsReceived || 0" />
    </van-cell-group>

    <div class="level-desc">
      <div class="title">信用等级说明</div>
      <div class="desc-item">
        <span class="level excellent">优秀</span>
        <span>90-100分</span>
      </div>
      <div class="desc-item">
        <span class="level good">良好</span>
        <span>70-89分</span>
      </div>
      <div class="desc-item">
        <span class="level fair">中等</span>
        <span>60-69分</span>
      </div>
      <div class="desc-item">
        <span class="level poor">较差</span>
        <span>0-59分</span>
      </div>
    </div>

    <div class="factors">
      <div class="title">影响因素</div>
      <div class="factor-item">
        <van-icon name="checked" color="#4cd964" />
        <span>完成订单 +1分</span>
      </div>
      <div class="factor-item">
        <van-icon name="checked" color="#4cd964" />
        <span>获得好评 +1分</span>
      </div>
      <div class="factor-item">
        <van-icon name="cross" color="#ff3b30" />
        <span>逾期归还 -2分</span>
      </div>
      <div class="factor-item">
        <van-icon name="cross" color="#ff3b30" />
        <span>投诉成立 -5分</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getUserCredit } from '@/api/user'
import { useUserStore } from '@/store/user'
import TopNav from '@/components/TopNav.vue'

const router = useRouter()
const goBack = () => router.back()

const userStore = useUserStore()
const credit = ref<any>({
  currentScore: 100,
  totalCompletedOrders: 0,
  positiveReviews: 0,
  neutralReviews: 0,
  negativeReviews: 0,
  lateReturns: 0,
  complaintsReceived: 0
})

const levelClass = computed(() => {
  const score = credit.value.currentScore || 0
  if (score >= 90) return 'excellent'
  if (score >= 70) return 'good'
  if (score >= 60) return 'fair'
  return 'poor'
})
const creditLevelText = computed(() => {
  const map: Record<string, string> = {
    excellent: '优秀',
    good: '良好',
    fair: '中等',
    poor: '较差'
  }
  return map[levelClass.value] || '未知'
})

onMounted(async () => {
  try {
    const res = await getUserCredit(userStore.userId)
    credit.value = res
  } catch (error) {
    // 加载失败时使用默认数据
    console.error('加载信用分失败:', error)
  }
})
</script>

<style scoped>
.credit {
  padding: 16px;
}
.credit-card {
  background: white;
  border-radius: 12px;
  padding: 24px;
  display: flex;
  align-items: center;
  justify-content: space-around;
  margin-bottom: 16px;
}
.score-circle .score {
  font-size: 48px;
  font-weight: bold;
  color: #007aff;
}
.score-circle .max {
  font-size: 24px;
  color: #999;
}
.level {
  font-size: 24px;
  padding: 8px 24px;
  border-radius: 40px;
  color: white;
}
.level.excellent { background-color: #4cd964; }
.level.good { background-color: #007aff; }
.level.fair { background-color: #ffaa00; }
.level.poor { background-color: #ff3b30; }

.level-desc, .factors {
  background: white;
  border-radius: 12px;
  padding: 16px;
  margin-top: 16px;
}
.title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 12px;
}
.desc-item {
  display: flex;
  align-items: center;
  padding: 8px 0;
}
.desc-item .level {
  width: 60px;
  padding: 4px 12px;
  border-radius: 40px;
  color: white;
  font-size: 12px;
  text-align: center;
  margin-right: 16px;
}
.factor-item {
  display: flex;
  align-items: center;
  padding: 8px 0;
  font-size: 14px;
  gap: 8px;
}
</style>