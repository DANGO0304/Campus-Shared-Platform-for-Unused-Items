<template>
  <div class="account-index">
    <!-- 顶部用户卡片 -->
    <div class="user-card" @click="goProfile">
      <img
        :src="useGetImageUrl(userInfo?.avatarUrl) || '/static/default-avatar.png'"
        class="avatar"
        alt="用户头像"
      />
      <div class="user-info">
        <h3 class="nickname">{{ userInfo?.nickname || '未登录' }}</h3>
        <p class="student-id">{{ userInfo?.studentId || '学号：未设置' }}</p>
        <div class="credit-tag" :class="getCreditClass(creditScore)">
          信用分：{{ creditScore }}
        </div>
      </div>
      <van-icon name="arrow" />
    </div>

    <!-- 余额卡片 -->
    <div class="balance-card" @click="goAccountDetails">
      <div class="balance-item">
        <span class="label">可用余额（元）</span>
        <span class="value">{{ availableBalance.toFixed(2) }}</span>
      </div>
      <div class="balance-item">
        <span class="label">冻结金额（元）</span>
        <span class="value">{{ frozenBalance.toFixed(2) }}</span>
      </div>
    </div>

    <!-- 功能菜单 -->
    <van-cell-group inset>
      <van-cell title="我的订单" is-link @click="goOrders" icon="orders-o" />
      <van-cell title="我的发布" is-link @click="goMyItems" icon="edit-o" />
      <van-cell title="我的收藏" is-link @click="goFavorites" icon="star-o" />
      <van-cell title="消息中心" is-link @click="goMessages" icon="chat-o" />
      <van-cell title="我的账户" is-link @click="goAccountDetails" icon="wallet-o" />
      <van-cell title="设置支付密码" is-link @click="goSetPayPassword" icon="lock-o" />
      <van-cell title="实名认证" is-link @click="goRealName" icon="id-card-o" />
      <van-cell title="信用分详情" is-link @click="goCredit" icon="credit-card-o" />
      <van-cell title="设置" is-link @click="goSettings" icon="setting-o" />
      <van-cell v-if="isAdmin" title="管理后台" is-link @click="goAdmin" icon="management-o" />
    </van-cell-group>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getAccountDetail } from '@/api/account'
import { getCurrentUser } from '@/api/auth'
import { useUserStore } from '@/store/user'
import { getImageUrl } from '@/utils/image'

// 确保 getImageUrl 函数可以在模板中使用
const useGetImageUrl = getImageUrl

const userStore = useUserStore()
const role = computed(() => userStore.role || '')
const router = useRouter()
const userInfo = ref<any>(null)
const availableBalance = ref(0)
const frozenBalance = ref(0)
const creditScore = ref(100) // 默认信用分

const loadData = async () => {
  try {
    // 加载账户信息
    const accountData = await getAccountDetail()
    availableBalance.value = accountData.availableBalance
    frozenBalance.value = accountData.frozenBalance
    
    // 加载用户信息
    const userData = await getCurrentUser()
    userInfo.value = userData
    creditScore.value = typeof userData.creditScore === 'number' ? userData.creditScore : (userData.creditScore?.currentScore || 100)
  } catch (error) {
    showToast('加载失败')
  }
}

const getCreditClass = (score: number) => {
  if (score >= 90) return 'credit-excellent'
  if (score >= 80) return 'credit-good'
  if (score >= 70) return 'credit-average'
  return 'credit-poor'
}

const goProfile = () => router.push({ name: 'UserProfile' })
const goOrders = () => router.push({ name: 'OrderList' })
const goMyItems = () => router.push({ name: 'MyItems' })
const goFavorites = () => router.push({ name: 'Favorites' })
const goMessages = () => router.push({ name: 'MessageList' })
const goAccountDetails = () => router.push({ name: 'AccountOperate' })
const goSetPayPassword = () => router.push({ name: 'SetPayPassword' })
const goRealName = () => router.push({ name: 'RealName' })
const goCredit = () => router.push({ name: 'Credit' })
const goSettings = () => router.push({ name: 'Settings' })
const goAdmin = () => router.push({ name: 'AdminHome' })

const isAdmin = computed(() => role.value === 'ADMIN') // 是否为管理员

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.account-index {
  padding: 16px;
  min-height: 100vh;
  background-color: #f5f5f5;
}

/* 用户卡片 */
.user-card {
  display: flex;
  align-items: center;
  background-color: white;
  padding: 20px;
  border-radius: 12px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: all 0.3s ease;
}

.user-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.avatar {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  margin-right: 16px;
  border: 2px solid #e8e8e8;
}

.user-info {
  flex: 1;
}

.nickname {
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 4px 0;
  color: #333;
}

.student-id {
  font-size: 14px;
  color: #666;
  margin: 0 0 8px 0;
}

.credit-tag {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
  color: white;
}

.credit-excellent {
  background-color: #34c759;
}

.credit-good {
  background-color: #007aff;
}

.credit-average {
  background-color: #ff9500;
}

.credit-poor {
  background-color: #ff3b30;
}

/* 余额卡片 */
.balance-card {
  background: linear-gradient(135deg, #007aff, #00aaff);
  padding: 24px;
  border-radius: 12px;
  color: white;
  margin-bottom: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.balance-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.balance-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
}

.balance-item .label {
  font-size: 14px;
  opacity: 0.9;
}

.balance-item .value {
  font-size: 24px;
  font-weight: bold;
}

/* 功能菜单 */
.van-cell-group {
  background-color: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.van-cell {
  font-size: 16px;
  border-bottom: 1px solid #f5f5f5;
}

.van-cell:last-child {
  border-bottom: none;
}

.van-cell__left-icon {
  color: #666;
  font-size: 20px;
}

/* 管理员相关样式 */
.admin-cell {
  background-color: #f0f9ff;
  border-left: 4px solid var(--primary-color);
}

.admin-tag {
  position: absolute;
  top: 20px;
  right: 20px;
  background-color: var(--primary-color);
  color: white;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .account-index {
    padding: 12px;
  }
  
  .user-card {
    padding: 16px;
  }
  
  .avatar {
    width: 50px;
    height: 50px;
  }
  
  .nickname {
    font-size: 16px;
  }
  
  .balance-card {
    padding: 20px;
  }
  
  .balance-item .value {
    font-size: 20px;
  }
  
  .admin-tag {
    top: 16px;
    right: 16px;
  }
}
</style>