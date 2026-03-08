<template>
  <div class="publish">
    <van-form @submit="handleSubmit">
      <van-field
        v-model="form.title"
        name="标题"
        label="标题"
        placeholder="例如：九成新iPad"
        :rules="[{ required: true, message: '请填写标题' }]"
      />
      <van-field name="分类" label="分类">
        <template #input>
          <van-dropdown-menu>
            <van-dropdown-item v-model="form.categoryId" :options="categoryOptions" />
          </van-dropdown-menu>
        </template>
      </van-field>
      <van-field name="租借类型" label="租借类型">
        <template #input>
          <van-radio-group v-model="form.rentalType" direction="horizontal">
            <van-radio name="DAILY">按天</van-radio>
            <van-radio name="WEEKLY">按周</van-radio>
            <van-radio name="MONTHLY">按月</van-radio>
            <van-radio name="LONG_TERM">长期</van-radio>
          </van-radio-group>
        </template>
      </van-field>
      <van-field
        v-model="form.pricePerUnit"
        name="单价"
        label="单价(元/天)"
        placeholder="15.00"
        :rules="[{ required: true, message: '请填写单价' }]"
      />
      <van-field
        v-model="form.deposit"
        name="押金"
        label="押金(元)"
        placeholder="500.00"
        :rules="[{ required: true, message: '请填写押金' }]"
      />
      <van-field
        v-model="form.location"
        name="取货地点"
        label="取货地点"
        placeholder="宿舍楼"
        :rules="[{ required: true, message: '请填写取货地点' }]"
      />
      <van-field name="校区" label="校区">
        <template #input>
          <van-radio-group v-model="form.campusArea" direction="horizontal">
            <van-radio name="HIGHER">高要</van-radio>
            <van-radio name="DINGHU">鼎湖</van-radio>
          </van-radio-group>
        </template>
      </van-field>
      <van-field name="成色" label="成色">
        <template #input>
          <van-radio-group v-model="form.conditionLevel" direction="horizontal">
            <van-radio name="NEW">全新</van-radio>
            <van-radio name="GOOD">良好</van-radio>
            <van-radio name="FAIR">一般</van-radio>
            <van-radio name="POOR">较差</van-radio>
          </van-radio-group>
        </template>
      </van-field>
      <van-field
        v-model="form.description"
        name="描述"
        label="描述"
        type="textarea"
        placeholder="物品详细描述"
      />
      <van-field name="图片" label="图片">
        <template #input>
          <van-uploader v-model="imageList" multiple :max-count="9" :after-read="afterRead" />
        </template>
      </van-field>

      <div style="margin: 16px;">
        <van-button round block type="primary" native-type="submit" :loading="submitting">
          发布物品
        </van-button>
      </div>
    </van-form>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getCategories, createItem } from '@/api/item'

const router = useRouter()
const form = ref({
  title: '',
  categoryId: '',
  rentalType: 'DAILY',
  pricePerUnit: '',
  deposit: '',
  minRentalDays: '',
  maxRentalDays: '',
  location: '',
  campusArea: 'HIGHER',
  conditionLevel: 'GOOD',
  description: ''
})
const imageList = ref<any[]>([])
const uploadFiles: File[] = []
const submitting = ref(false)
const categories = ref<any[]>([])
const categoryOptions = ref<any[]>([])

onMounted(async () => {
  const data = await getCategories()
  categories.value = data
  categoryOptions.value = data.map(c => ({
    text: c.name,
    value: c.id
  }))
})

const afterRead = (file: any) => {
  uploadFiles.push(file.file)
}

const handleSubmit = async () => {
  if (uploadFiles.length === 0) {
    showToast('请上传至少一张图片')
    return
  }
  submitting.value = true
  try {
    const formData = new FormData()
    Object.keys(form.value).forEach(key => {
      formData.append(key, String(form.value[key as keyof typeof form.value]))
    })
    uploadFiles.forEach(file => formData.append('images', file))
    await createItem(formData as any)
    showToast({ message: '发布成功，等待审核', type: 'success' })
    router.back()
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.publish {
  padding: 20px;
}
</style>