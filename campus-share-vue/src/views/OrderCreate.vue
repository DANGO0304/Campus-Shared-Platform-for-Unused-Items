<template>
  <div class="order-create">
    <TopNav title="创建订单" @click-left="goBack" />
    <div v-if="item" class="item-summary">
      <h3>物品信息</h3>
      <div class="item-card">
        <img :src="getImageUrl(item.mainImage)" class="item-card-img" @error="handleImageError" />
        <div class="item-card-info">
          <h4 class="item-card-title">{{ item.title }}</h4>
          <p class="item-card-price">¥{{ item.pricePerUnit }}/天</p>
        </div>
      </div>
    </div>

    <van-form @submit="handleSubmit">
      <van-field
        v-model="form.startDate"
        name="开始日期"
        label="开始日期"
        placeholder="选择开始日期"
        :rules="[{ required: true, message: '请选择开始日期' }]"
        readonly
        @click="showStartPicker = true"
      />
      <van-field
        v-model="form.endDate"
        name="结束日期"
        label="结束日期"
        placeholder="选择结束日期"
        :rules="[{ required: true, message: '请选择结束日期' }]"
        readonly
        @click="showEndPicker = true"
      />
      <van-field
        v-model="form.message"
        name="留言"
        label="留言"
        type="textarea"
        placeholder="给物主的留言（选填）"
      />
      <div style="margin: 16px;">
        <van-button round block type="primary" native-type="submit" :loading="submitting">
          提交订单
        </van-button>
      </div>
    </van-form>

    <van-popup v-model:show="showStartPicker" position="bottom">
      <van-date-picker
        v-model="startDateValue"
        title="选择开始日期"
        :min-date="minDate"
        @confirm="confirmStart"
        @cancel="showStartPicker = false"
      />
    </van-popup>
    <van-popup v-model:show="showEndPicker" position="bottom">
      <van-date-picker
        v-model="endDateValue"
        title="选择结束日期"
        :min-date="minEndDate"
        @confirm="confirmEnd"
        @cancel="showEndPicker = false"
      />
    </van-popup>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getItemDetail } from '@/api/item'
import { createOrder } from '@/api/order'
import { getImageUrl } from '@/utils/image'
import TopNav from '@/components/TopNav.vue'

const route = useRoute()
const router = useRouter()
const itemId = Number(route.params.itemId)
const goBack = () => router.back()
const item = ref<any>(null)
const form = ref({
  startDate: '',
  endDate: '',
  message: ''
})
const submitting = ref(false)

const showStartPicker = ref(false)
const showEndPicker = ref(false)
const startDateValue = ref([])
const endDateValue = ref([])
const minDate = new Date()

const minEndDate = computed(() => {
  if (form.value.startDate) {
    return new Date(form.value.startDate)
  }
  return minDate
})

onMounted(async () => {
  item.value = await getItemDetail(itemId)
})

const confirmStart = ({ selectedValues }: any) => {
  form.value.startDate = selectedValues.join('-')
  showStartPicker.value = false
}
const confirmEnd = ({ selectedValues }: any) => {
  form.value.endDate = selectedValues.join('-')
  showEndPicker.value = false
}

const handleSubmit = async () => {
  if (!form.value.startDate || !form.value.endDate) {
    showToast('请选择日期')
    return
  }
  submitting.value = true
  try {
    await createOrder({
      itemId,
      startDate: form.value.startDate,
      endDate: form.value.endDate,
      message: form.value.message
    })
    showToast({ message: '订单已提交', type: 'success' })
    router.back()
  } finally {
    submitting.value = false
  }
}

const handleImageError = (event: Event) => {
  const target = event.target as HTMLImageElement
  target.src = '/vite.svg'
}
</script>

<style scoped>
.order-create {
  padding: 20px;
}
.item-summary {
  margin-bottom: 20px;
}

.item-card {
  display: flex;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  padding: 12px;
}

.item-card-img {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  object-fit: cover;
  margin-right: 12px;
}

.item-card-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.item-card-title {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 8px 0;
  color: #333;
}

.item-card-price {
  font-size: 14px;
  color: #ff4d4f;
  margin: 0;
  font-weight: 500;
}
</style>