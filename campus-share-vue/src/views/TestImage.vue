<template>
  <div class="test-image">
    <h1>测试图片加载</h1>
    <button @click="loadItem">加载物品详情</button>
    <div v-if="item">
      <h2>{{ item.title }}</h2>
      <p>主图: {{ item.mainImage }}</p>
      <p>图片数量: {{ item.images?.length }}</p>
      <div class="images">
        <div v-for="(img, index) in item.images" :key="index" class="image-item">
          <img :src="getImageUrl(img)" :alt="`图片${Number(index)+1}`" />
          <p>{{ img }}</p>
          <p>处理后: {{ getImageUrl(img) }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { getItemDetail } from '@/api/item'
import { getImageUrl } from '@/utils/image'

const item = ref<any>(null)

const loadItem = async () => {
  try {
    const data = await getItemDetail(3)
    item.value = data
    console.log('物品数据:', data)
    console.log('图片路径:', data.images)
  } catch (error) {
    console.error('加载失败:', error)
  }
}
</script>

<style scoped>
.test-image {
  padding: 20px;
}

.images {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 20px;
}

.image-item {
  width: 200px;
  border: 1px solid #ddd;
  padding: 10px;
  border-radius: 4px;
}

.image-item img {
  width: 100%;
  height: 150px;
  object-fit: cover;
  border-radius: 4px;
}

.image-item p {
  margin-top: 10px;
  font-size: 12px;
  color: #666;
  word-break: break-all;
}
</style>