<template>
  <div class="publish-item">
    <!-- 顶部导航栏 -->
    <div class="nav-bar">
      <van-icon name="arrow-left" @click="goBack" />
      <div class="nav-title">发布物品</div>
      <div class="nav-right">
        <van-button size="small" type="primary" @click="handleSubmit" :loading="loading">发布</van-button>
      </div>
    </div>

    <!-- 发布表单 -->
    <van-form @submit="handleSubmit" class="publish-form">
      <!-- 标题 -->
      <van-field
        v-model="form.title"
        name="标题"
        label="标题"
        placeholder="请输入物品标题"
        :rules="[{ required: true, message: '请填写标题' }, { validator: (val) => val.length >= 2, message: '标题至少2个字符' }, { validator: (val) => val.length <= 50, message: '标题最多50个字符' }]"
        clearable
      />

      <!-- 分类 -->
      <van-field
        v-model="categoryName"
        name="分类"
        label="分类"
        placeholder="请选择分类"
        :rules="[{ required: true, message: '请选择分类' }]"
        readonly
        @click="showCategoryPicker = true"
      />
      <van-popup v-model:show="showCategoryPicker" position="bottom">
        <van-picker
          v-model="categoryId"
          :columns="categories"
          title="选择分类"
          @confirm="confirmCategory"
          @cancel="showCategoryPicker = false"
        />
      </van-popup>

      <!-- 租借类型 -->
      <van-field
        v-model="rentalTypeText"
        name="租借类型"
        label="租借类型"
        placeholder="请选择租借类型"
        :rules="[{ required: true, message: '请选择租借类型' }]"
        readonly
        @click="showRentalTypePicker = true"
      />
      <van-popup v-model:show="showRentalTypePicker" position="bottom">
        <van-picker
          v-model="form.rentalType"
          :columns="rentalTypes"
          title="选择租借类型"
          @confirm="confirmRentalType"
          @cancel="showRentalTypePicker = false"
        />
      </van-popup>

      <!-- 价格 -->
      <van-field
        v-model="form.pricePerUnit"
        name="价格"
        label="价格"
        placeholder="请输入每日租金"
        type="number"
        :rules="[{ required: true, message: '请填写价格' }, { validator: validateNumber, message: '价格必须大于0' }]"
        clearable
      />

      <!-- 押金 -->
      <van-field
        v-model="form.deposit"
        name="押金"
        label="押金"
        placeholder="请输入押金金额"
        type="number"
        :rules="[{ required: true, message: '请填写押金' }, { validator: validateNumber, message: '押金必须大于0' }]"
        clearable
      />

      <!-- 取货地点 -->
      <van-field
        v-model="form.location"
        name="取货地点"
        label="取货地点"
        placeholder="请输入详细取货地点"
        :rules="[{ required: true, message: '请填写取货地点' }]"
        clearable
      />

      <!-- 校区 -->
      <van-field
        v-model="campusText"
        name="校区"
        label="校区"
        placeholder="请选择校区"
        :rules="[{ required: true, message: '请选择校区' }]"
        readonly
        @click="showCampusPicker = true"
      />
      <van-popup v-model:show="showCampusPicker" position="bottom">
        <van-picker
          v-model="form.campusArea"
          :columns="campusOptions"
          title="选择校区"
          @confirm="confirmCampus"
          @cancel="showCampusPicker = false"
        />
      </van-popup>

      <!-- 成色 -->
      <van-field
        v-model="conditionText"
        name="成色"
        label="成色"
        placeholder="请选择物品成色"
        :rules="[{ required: true, message: '请选择成色' }]"
        readonly
        @click="showConditionPicker = true"
      />
      <van-popup v-model:show="showConditionPicker" position="bottom">
        <van-picker
          v-model="form.conditionLevel"
          :columns="conditionOptions"
          title="选择成色"
          @confirm="confirmCondition"
          @cancel="showConditionPicker = false"
        />
      </van-popup>

      <!-- 描述 -->
      <van-field
        v-model="form.description"
        name="描述"
        label="描述"
        type="textarea"
        placeholder="请详细描述物品信息，包括使用情况、租借规则等"
        :rules="[{ required: true, message: '请填写描述' }, { validator: (val) => val.length >= 10, message: '描述至少10个字符' }, { validator: (val) => val.length <= 200, message: '描述最多200个字符' }]"
        rows="4"
      />

      <!-- 图片上传 -->
      <div class="form-section">
        <h4>图片上传</h4>
        <van-uploader
          v-model="uploadedImages"
          :max-count="9"
          :after-read="handleAfterRead"
          :before-delete="handleBeforeDelete"
          multiple
          accept="image/*"
        />
        <p class="tip">最多上传9张图片，第一张将作为封面图</p>
      </div>
    </van-form>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getCategories, createItem } from '@/api/item'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

// 表单数据
const form = ref({
  title: '',
  categoryId: 0,
  rentalType: [],
  pricePerUnit: '',
  deposit: '',
  location: '',
  campusArea: [],
  conditionLevel: [],
  description: '',
  images: [] as File[]
})

// 临时数据
const categoryId = ref([])
const categoryName = ref('')
const rentalTypeText = ref('')
const campusText = ref('')
const conditionText = ref('')
const uploadedImages = ref<any[]>([])
const categories = ref<any[]>([])
const loading = ref(false)

// 选择器状态
const showCategoryPicker = ref(false)
const showRentalTypePicker = ref(false)
const showCampusPicker = ref(false)
const showConditionPicker = ref(false)

// 选项数据
const rentalTypes = [
  { text: '日租', value: 'DAILY' },
  { text: '周租', value: 'WEEKLY' },
  { text: '月租', value: 'MONTHLY' },
  { text: '长期', value: 'LONG_TERM' }
]

const campusOptions = [
  { text: '高要校区', value: 'HIGHER' },
  { text: '鼎湖校区', value: 'DINGHU' }
]

const conditionOptions = [
  { text: '全新', value: 'NEW' },
  { text: '良好', value: 'GOOD' },
  { text: '一般', value: 'FAIR' },
  { text: '较差', value: 'POOR' }
]

// 加载分类
const loadCategories = async () => {
  try {
    const data = await getCategories()
    categories.value = data.map((cat: any) => ({
      text: cat.name,
      value: cat.id
    }))
  } catch (error) {
    showToast('加载分类失败')
  }
}

// 验证数字
const validateNumber = (val: string) => parseFloat(val) > 0

// 处理图片上传
const handleAfterRead = async (file: any) => {
  try {
    form.value.images.push(file.file)
    showToast('图片添加成功')
  } catch (error) {
    showToast('添加图片失败')
  }
}

// 处理图片删除
const handleBeforeDelete = (_file: any, index: number) => {
  form.value.images.splice(index, 1)
  return true
}

// 确认分类
const confirmCategory = () => {
  const selectedValue = categoryId.value[0] // Picker返回的是数组
  const selected = categories.value.find(cat => cat.value === selectedValue)
  if (selected) {
    categoryName.value = selected.text
    form.value.categoryId = selectedValue
  }
  showCategoryPicker.value = false
}

// 确认租借类型
const confirmRentalType = () => {
  const selectedValue = form.value.rentalType[0] // Picker返回的是数组
  const selected = rentalTypes.find(type => type.value === selectedValue)
  if (selected) {
    rentalTypeText.value = selected.text
  }
  showRentalTypePicker.value = false
}

// 确认校区
const confirmCampus = () => {
  const selectedValue = form.value.campusArea[0] // Picker返回的是数组
  const selected = campusOptions.find(option => option.value === selectedValue)
  if (selected) {
    campusText.value = selected.text
  }
  showCampusPicker.value = false
}

// 确认成色
const confirmCondition = () => {
  const selectedValue = form.value.conditionLevel[0] // Picker返回的是数组
  const selected = conditionOptions.find(option => option.value === selectedValue)
  if (selected) {
    conditionText.value = selected.text
  }
  showConditionPicker.value = false
}

// 提交表单
const handleSubmit = async () => {
  if (!userStore.isLoggedIn) {
    router.push('/login')
    return
  }
  
  if (form.value.images.length === 0) {
    showToast('请至少上传一张图片')
    return
  }
  
  loading.value = true
  try {
    showToast({ message: '发布中...' })
    await createItem({
      title: form.value.title,
      categoryId: form.value.categoryId,
      rentalType: form.value.rentalType[0] || '',
      pricePerUnit: parseFloat(form.value.pricePerUnit),
      deposit: parseFloat(form.value.deposit),
      location: form.value.location,
      campusArea: form.value.campusArea[0] || '',
      conditionLevel: form.value.conditionLevel[0] || '',
      description: form.value.description,
      images: form.value.images
    })
    showToast({ message: '发布成功', type: 'success' })
    router.push({ name: 'Home' })
  } catch (error) {
    showToast('发布失败，请重试')
  } finally {
    loading.value = false
    showToast({ message: '', duration: 0, forbidClick: false })
  }
}

// 返回
const goBack = () => router.back()

onMounted(() => {
  loadCategories()
})
</script>

<style scoped>
.publish-item {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 20px;
}

/* 导航栏 */
.nav-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background-color: white;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.nav-title {
  font-size: 16px;
  font-weight: 600;
}

.nav-right {
  width: 80px;
  text-align: right;
}

/* 表单 */
.publish-form {
  background-color: white;
  margin: 12px;
  padding: 16px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.form-section {
  margin-top: 20px;
}

.form-section h4 {
  margin: 0 0 12px 0;
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.tip {
  font-size: 12px;
  color: #999;
  margin-top: 8px;
  margin-bottom: 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .nav-bar {
    padding: 10px 16px;
  }
  
  .publish-form {
    margin: 8px;
    padding: 12px;
  }
}
</style>