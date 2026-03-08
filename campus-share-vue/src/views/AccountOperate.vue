<template>
  <div class="account-operate">
    <!-- 顶部导航栏 -->
    <TopNav title="账户操作" @click-left="goBack" />
    <div class="balance-card">
      <div class="label">当前余额（元）</div>
      <div class="value">¥{{ balance.toFixed(2) }}</div>
    </div>

    <van-tabs v-model:active="type">
      <van-tab title="充值" name="recharge" />
      <van-tab title="提现" name="withdraw" />
    </van-tabs>

    <van-form @submit="handleSubmit">
      <van-field
        v-model="amount"
        name="金额"
        label="金额"
        type="number"
        placeholder="请输入金额"
        :rules="[{ required: true, message: '请填写金额' }, { validator: validateAmount, message: '金额必须大于0' }]"
      />
      <van-field
        v-if="type === 'withdraw'"
        v-model="payPassword"
        name="支付密码"
        label="支付密码"
        type="password"
        placeholder="请输入支付密码"
        :rules="[{ required: true, message: '请填写支付密码' }]"
      />
      <div style="margin: 16px;">
        <van-button round block type="primary" native-type="submit" :loading="submitting">
          {{ type === 'recharge' ? '充值' : '提现' }}
        </van-button>
      </div>
    </van-form>

    <div class="history-link" @click="goTransactions">
      <span>查看交易记录</span>
      <van-icon name="arrow" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast, showDialog } from 'vant'
import { getAccountDetail, recharge, withdraw } from '@/api/account'
import TopNav from '@/components/TopNav.vue'

const route = useRoute()
const router = useRouter()
const goBack = () => router.back()
const type = ref((typeof route.query.type === 'string' ? route.query.type : 'recharge'))
const amount = ref('')
const payPassword = ref('')
const balance = ref(0)
const hasPayPassword = ref(true) // 默认有支付密码
const submitting = ref(false)

const validateAmount = (val: string) => parseFloat(val) > 0

const loadBalance = async () => {
  const data = await getAccountDetail()
  balance.value = data.availableBalance
  hasPayPassword.value = data.hasPayPassword || false
}

const handleSubmit = async () => {
  submitting.value = true
  try {
    if (type.value === 'recharge') {
      await recharge({ amount: parseFloat(amount.value) })
      showToast({ message: '充值成功', type: 'success' })
      setTimeout(() => router.back(), 1500)
    } else {
      // 检查是否设置了支付密码
      if (!hasPayPassword.value) {
        showDialog({
          title: '提示',
          message: '您还未设置支付密码，请先设置支付密码',
          confirmButtonText: '去设置',
          cancelButtonText: '取消'
        }).then(() => {
          router.push({ name: 'SetPayPassword' })
        })
      } else {
        await withdraw({
          amount: parseFloat(amount.value),
          payPassword: payPassword.value
        })
        showToast({ message: '提现申请已提交', type: 'success' })
        setTimeout(() => router.back(), 1500)
      }
    }
  } finally {
    submitting.value = false
  }
}

const goTransactions = () => router.push('/account/transactions')

onMounted(() => {
  loadBalance()
})
</script>

<style scoped>
.account-operate {
  padding: 16px;
}
.balance-card {
  background: linear-gradient(135deg, #007aff, #00aaff);
  padding: 24px;
  border-radius: 12px;
  color: white;
  text-align: center;
  margin-bottom: 16px;
}
.balance-card .label {
  font-size: 14px;
  opacity: 0.9;
}
.balance-card .value {
  font-size: 36px;
  font-weight: bold;
  margin-top: 8px;
}
.history-link {
  margin-top: 16px;
  text-align: right;
  color: #007aff;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 4px;
}
</style>