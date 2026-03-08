<template>
  <div class="order-evaluate">
    <div class="rating">
      <span class="label">评分：</span>
      <van-rate v-model="rating" :size="24" />
    </div>

    <van-field
      v-model="content"
      name="评价内容"
      label="评价内容"
      type="textarea"
      placeholder="写下你的评价（选填）"
      :maxlength="200"
    />

    <div style="margin: 16px;">
      <van-button round block type="primary" @click="handleSubmit" :loading="submitting">
        提交评价
      </van-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import { createEvaluation as apiCreateEvaluation } from '@/api/evaluation'

const route = useRoute()
const router = useRouter()
const orderId = Number(route.params.orderId)

const rating = ref(5)
const content = ref('')
const submitting = ref(false)

const handleSubmit = async () => {
  submitting.value = true
  try {
    await apiCreateEvaluation({
      orderId,
      rating: rating.value,
      content: content.value
    })
    showToast({ message: '评价成功', type: 'success' })
    router.back()
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.order-evaluate {
  padding: 20px;
}
.rating {
  display: flex;
  align-items: center;
  background: white;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 12px;
}
.label {
  font-size: 16px;
  margin-right: 16px;
}
</style>