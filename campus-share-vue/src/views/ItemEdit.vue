<template>
  <div class="item-edit">
    <TopNav title="编辑物品" @click-left="goBack" />
    <van-form @submit="handleSubmit">
      <van-field
        v-model="form.title"
        name="标题"
        label="标题"
        placeholder="物品标题"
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
        type="number"
        placeholder="15.00"
        :rules="[{ required: true, message: '请填写单价' }, { validator: validatePrice, message: '请输入有效的价格' }]"
      />
      <van-field
        v-model="form.deposit"
        name="押金"
        label="押金(元)"
        type="number"
        placeholder="500.00"
        :rules="[{ required: true, message: '请填写押金' }, { validator: validatePrice, message: '请输入有效的押金' }]"
      />
      <van-field
        v-model="form.minRentalDays"
        name="最小租借天数"
        label="最小租借天数"
        type="number"
        placeholder="1"
        :rules="[{ validator: validateDays, message: '请输入有效的天数' }]"
      />
      <van-field
        v-model="form.maxRentalDays"
        name="最大租借天数"
        label="最大租借天数"
        type="number"
        placeholder="30"
        :rules="[{ validator: validateDays, message: '请输入有效的天数' }]"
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
        rows="4"
      />
      
      <van-field name="现有图片" label="现有图片">
        <template #input>
          <div class="image-preview">
            <div v-for="(img, idx) in existingImages" :key="idx" class="image-wrapper">
              <img :src="img" class="preview-img" />
              <van-icon name="close" class="remove" @click="removeImage(idx)" />
            </div>
            <div v-if="existingImages.length === 0" class="empty-images">
              暂无图片
            </div>
          </div>
        </template>
      </van-field>
      
      <van-field name="新增图片" label="新增图片">
        <template #input>
          <van-uploader 
            v-model="newImageList" 
            multiple 
            :max-count="9 - existingImages.length" 
            :after-read="afterRead"
            :before-read="beforeRead"
            :preview-size="80"
          />
        </template>
      </van-field>

      <div style="margin: 16px;">
        <van-button round block type="primary" native-type="submit" :loading="submitting">
          保存修改
        </van-button>
      </div>
    </van-form>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'
import { getCategories, getItemDetail, updateItem } from '@/api/item'
import TopNav from '@/components/TopNav.vue'

const route = useRoute()
const router = useRouter()
const itemId = Number(route.params.id)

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
const existingImages = ref<string[]>([])
const newImageList = ref<any[]>([])
const uploadFiles: File[] = []
const deletedImages = ref<number[]>([])
const submitting = ref(false)
const categories = ref<any[]>([])
const categoryOptions = ref<any[]>([])

const goBack = () => router.back()

const validatePrice = (value: string) => {
  const price = parseFloat(value)
  return !isNaN(price) && price >= 0
}

const validateDays = (value: string) => {
  if (!value) return true
  const days = parseInt(value)
  return !isNaN(days) && days > 0
}

const beforeRead = (file: any) => {
  const maxSize = 5 * 1024 * 1024 // 5MB
  if (file.size > maxSize) {
    showToast('图片大小不能超过5MB')
    return false
  }
  const validTypes = ['image/jpeg', 'image/png', 'image/gif']
  if (!validTypes.includes(file.type)) {
    showToast('只支持JPG、PNG、GIF格式的图片')
    return false
  }
  return true
}

onMounted(async () => {
  try {
    const categoriesData = await getCategories()
    categories.value = Array.isArray(categoriesData) ? categoriesData : []
    categoryOptions.value = categories.value.map(c => ({
      text: c.name,
      value: c.id
    }))
    if (categoryOptions.value.length === 0) {
      showToast('暂无分类数据')
    }
    await loadItem()
  } catch (error) {
    showToast('加载分类数据失败')
  }
})

const loadItem = async () => {
  try {
    const data = await getItemDetail(itemId)
    form.value = {
      title: data.title,
      categoryId: String(data.category.id),
      rentalType: data.rentalType,
      pricePerUnit: String(data.pricePerUnit),
      deposit: String(data.deposit),
      minRentalDays: data.minRentalDays ? String(data.minRentalDays) : '',
      maxRentalDays: data.maxRentalDays ? String(data.maxRentalDays) : '',
      location: data.location,
      campusArea: data.campusArea,
      conditionLevel: data.conditionLevel,
      description: data.description || ''
    }
    existingImages.value = data.images || []
  } catch (error) {
    showToast('加载物品详情失败')
  }
}

const afterRead = (file: any) => {
  uploadFiles.push(file.file)
}

const removeImage = (index: number) => {
  showConfirmDialog({
    title: '提示',
    message: '确定删除这张图片吗？'
  }).then(() => {
    existingImages.value.splice(index, 1)
    // 记录要删除的图片索引，实际项目中可能需要传递图片ID给后端
    deletedImages.value.push(index)
  })
}

const handleSubmit = async () => {
  submitting.value = true
  try {
    // 验证表单
    if (!form.value.title) {
      showToast('请填写标题')
      return
    }
    if (!form.value.categoryId) {
      showToast('请选择分类')
      return
    }
    if (!form.value.pricePerUnit || parseFloat(form.value.pricePerUnit) <= 0) {
      showToast('请填写有效的单价')
      return
    }
    if (!form.value.deposit || parseFloat(form.value.deposit) < 0) {
      showToast('请填写有效的押金')
      return
    }
    if (!form.value.location) {
      showToast('请填写取货地点')
      return
    }

    // 构建符合API要求的请求对象
    const updateData = {
      title: form.value.title,
      categoryId: Number(form.value.categoryId),
      description: form.value.description,
      rentalType: form.value.rentalType,
      pricePerUnit: parseFloat(form.value.pricePerUnit),
      deposit: parseFloat(form.value.deposit),
      minRentalDays: form.value.minRentalDays ? parseInt(form.value.minRentalDays) : undefined,
      maxRentalDays: form.value.maxRentalDays ? parseInt(form.value.maxRentalDays) : undefined,
      location: form.value.location,
      campusArea: form.value.campusArea,
      conditionLevel: form.value.conditionLevel,
      newImages: uploadFiles.length > 0 ? uploadFiles : undefined,
      deleteImageIds: deletedImages.value.length > 0 ? deletedImages.value : undefined
    }
    
    await updateItem(itemId, updateData)
    showToast({ message: '修改成功', type: 'success' })
    router.back()
  } catch (error: any) {
    showToast(error.message || '修改失败，请重试')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.item-edit {
  padding: 16px;
  min-height: 100vh;
  background-color: #f5f5f5;
}

/* 表单样式 */
.van-form {
  background-color: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 图片预览样式 */
.image-preview {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding: 8px 0;
}

.image-wrapper {
  position: relative;
  width: 80px;
  height: 80px;
  border-radius: 4px;
  overflow: hidden;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.image-wrapper:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

.preview-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.remove {
  position: absolute;
  top: -8px;
  right: -8px;
  background: white;
  border-radius: 50%;
  padding: 2px;
  cursor: pointer;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
  transition: all 0.3s ease;
}

.remove:hover {
  background: #ff3b30;
  color: white;
}

/* 空图片状态 */
.empty-images {
  width: 100%;
  padding: 20px 0;
  text-align: center;
  color: #999;
  font-size: 14px;
  background-color: #f9f9f9;
  border-radius: 4px;
  border: 1px dashed #e8e8e8;
}

/* 上传组件样式 */
:deep(.van-uploader__preview-image) {
  border-radius: 4px;
  overflow: hidden;
}

:deep(.van-uploader__upload) {
  border-radius: 4px;
  border: 1px dashed #e8e8e8;
  background-color: #f9f9f9;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .item-edit {
    padding: 12px;
  }
  
  .image-wrapper {
    width: 70px;
    height: 70px;
  }
  
  :deep(.van-uploader__preview) {
    width: 70px;
    height: 70px;
  }
  
  :deep(.van-uploader__upload) {
    width: 70px;
    height: 70px;
  }
  
  .van-field__label {
    width: 80px;
  }
  
  .van-field__control {
    margin-left: 80px;
  }
}

@media (max-width: 480px) {
  .image-wrapper {
    width: 60px;
    height: 60px;
  }
  
  :deep(.van-uploader__preview) {
    width: 60px;
    height: 60px;
  }
  
  :deep(.van-uploader__upload) {
    width: 60px;
    height: 60px;
  }
  
  .van-field__label {
    width: 70px;
    font-size: 14px;
  }
  
  .van-field__control {
    margin-left: 70px;
  }
}
</style>