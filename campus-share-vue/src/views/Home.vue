<template>
  <div class="home">
    <!-- 顶部搜索栏 -->
    <div class="search-bar">
      <van-search
        v-model="keyword"
        placeholder="搜索你需要的物品"
        @search="handleSearch"
        @input="handleInput"
        shape="round"
        background="#f5f5f5"
        clearable
        show-action
        @clear="handleClear"
      >
        <template #action>
          <van-button size="small" type="primary" @click="handleSearch">搜索</van-button>
        </template>
      </van-search>
    </div>
    
    <!-- 分类标签 -->
    <div class="category-tabs">
      <van-tabs v-model:active="currentCategory" @change="handleCategoryChange" swipeable>
        <van-tab title="全部" :name="undefined" />
        <van-tab v-for="cat in categories" :key="cat.id" :title="cat.name" :name="cat.id" />
      </van-tabs>
    </div>

    <!-- 排序栏 -->
    <div class="sort-bar">
      <van-button 
        v-for="option in sortOptions" 
        :key="option.value"
        :type="sortBy === option.value ? 'primary' : 'default'"
        size="small"
        @click="handleSortChange(option.value)"
      >
        {{ option.text }}
      </van-button>
    </div>

    <!-- 物品列表 -->
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh" success-text="刷新成功">
      <van-list
        v-model:loading="loading"
        :finished="finished"
        finished-text="没有更多了"
        @load="onLoad"
        class="item-list"
        :immediate-check="false"
      >
        <!-- 加载中骨架屏 -->
        <template v-if="loading && itemList.length === 0">
          <div v-for="i in 5" :key="`skeleton-${i}`" class="item-card skeleton">
            <div class="item-image">
              <div class="skeleton-image"></div>
            </div>
            <div class="item-info">
              <div class="skeleton-title"></div>
              <div class="skeleton-desc"></div>
              <div class="skeleton-meta"></div>
              <div class="skeleton-footer"></div>
            </div>
          </div>
        </template>
        
        <!-- 空状态 -->
        <template v-else-if="itemList.length === 0 && !loading">
          <van-empty description="暂无物品" />
        </template>
        
        <!-- 物品列表 -->
        <template v-else>
          <div 
            v-for="item in itemList" 
            :key="item.id" 
            class="item-card fade-in"
            @click="goDetail(item.id)"
          >
            <div class="item-image">
              <img
                :src="getImageUrl(item.mainImage)"
                alt="物品图片"
                class="item-image-img"
                @error="handleImageError"
              />
              <div v-if="item.status === 'RENTING'" class="status-badge renting">租借中</div>
            </div>
            <div class="item-info">
              <h3 class="item-title">{{ item.title }}</h3>
              <p class="item-desc">{{ (item as any).description || '暂无描述' }}</p>
              <div class="item-meta">
                <span class="item-campus">{{ getCampusText(item.campusArea) }}</span>
                <span class="item-rental-type">{{ getRentalTypeText(item.rentalType) }}</span>
              </div>
              <div class="item-stats">
                <span class="item-view">👁 {{ item.viewCount }}</span>
                <span class="item-favorite">⭐ {{ item.favoriteCount }}</span>
              </div>
              <div class="item-footer">
                <span class="item-price">¥{{ item.pricePerUnit }}/天</span>
                <span class="item-deposit">押金 ¥{{ item.deposit }}</span>
              </div>
            </div>
          </div>
        </template>
      </van-list>
    </van-pull-refresh>

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { getCategories, searchItems, ItemSimpleResponse } from '@/api/item'
import { getImageUrl } from '@/utils/image'

const router = useRouter()
const keyword = ref('')
const categories = ref<any[]>([])
const currentCategory = ref<number | undefined>(undefined)
const itemList = ref<ItemSimpleResponse[]>([])
const page = ref(1)
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)
const searchTimeout = ref<number | null>(null)

// 排序
const sortBy = ref('CREATED_DESC')
const sortOptions = [
  { text: '最新', value: 'CREATED_DESC' },
  { text: '价格最低', value: 'PRICE_ASC' },
  { text: '价格最高', value: 'PRICE_DESC' },
  { text: '最热门', value: 'VIEW_COUNT_DESC' }
]

// 计算属性：搜索参数
const searchParams = computed(() => ({
  keyword: keyword.value,
  categoryId: currentCategory.value,
  sortBy: sortBy.value,
  page: page.value,
  size: 10
}))

const loadCategories = async () => {
  try {
    const response = await getCategories()
    categories.value = response
  } catch (error) {
    // 添加模拟分类数据
    categories.value = [
      { id: 1, name: '电子产品' },
      { id: 2, name: '书籍教材' },
      { id: 3, name: '运动器材' },
      { id: 4, name: '生活用品' },
      { id: 5, name: '其他' }
    ]
  }
}

const loadItems = async (reset = false) => {
  if (reset) {
    page.value = 1
    finished.value = false
    itemList.value = []
  }
  if (finished.value) return
  loading.value = true
  try {
    const data = await searchItems(searchParams.value)
    if (reset) {
      itemList.value = data.records
    } else {
      itemList.value.push(...data.records)
    }
    page.value++
    if (page.value > data.pages) finished.value = true
  } catch (error) {
    // 添加模拟物品数据
    if (reset) {
      itemList.value = [
        {
          id: 1,
          title: '全新 iPhone 15 Pro',
          description: '全新未拆封，支持验货',
          pricePerUnit: 100,
          deposit: 500,
          mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPhone%2015%20Pro%20smartphone&image_size=square',
          status: 'AVAILABLE',
          campusArea: 'HIGHER',
          rentalType: 'DAILY',
          location: '高要校区宿舍',
          isVerified: true,
          viewCount: 100,
          favoriteCount: 20,
          owner: {},
          createTime: new Date().toISOString()
        },
        {
          id: 2,
          title: 'MacBook Pro 2023',
          description: '14英寸，M2 Pro芯片',
          pricePerUnit: 200,
          deposit: 1000,
          mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=MacBook%20Pro%20laptop&image_size=square',
          status: 'AVAILABLE',
          campusArea: 'DINGHU',
          rentalType: 'DAILY',
          location: '鼎湖校区宿舍',
          isVerified: true,
          viewCount: 80,
          favoriteCount: 15,
          owner: {},
          createTime: new Date().toISOString()
        },
        {
          id: 3,
          title: '大学英语四级词汇书',
          description: '几乎全新，有笔记',
          pricePerUnit: 5,
          deposit: 20,
          mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=English%20vocabulary%20book&image_size=square',
          status: 'AVAILABLE',
          campusArea: 'HIGHER',
          rentalType: 'WEEKLY',
          location: '高要校区图书馆',
          isVerified: true,
          viewCount: 50,
          favoriteCount: 10,
          owner: {},
          createTime: new Date().toISOString()
        },
        {
          id: 4,
          title: '篮球',
          description: '斯伯丁篮球，9成新',
          pricePerUnit: 10,
          deposit: 50,
          mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=basketball&image_size=square',
          status: 'AVAILABLE',
          campusArea: 'DINGHU',
          rentalType: 'DAILY',
          location: '鼎湖校区体育馆',
          isVerified: true,
          viewCount: 60,
          favoriteCount: 12,
          owner: {},
          createTime: new Date().toISOString()
        },
        {
          id: 5,
          title: '洗衣机',
          description: '全自动洗衣机，使用一年',
          pricePerUnit: 30,
          deposit: 200,
          mainImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=washing%20machine&image_size=square',
          status: 'AVAILABLE',
          campusArea: 'HIGHER',
          rentalType: 'MONTHLY',
          location: '高要校区宿舍',
          isVerified: true,
          viewCount: 40,
          favoriteCount: 8,
          owner: {},
          createTime: new Date().toISOString()
        }
      ]
    }
    finished.value = true
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  loadItems(true)
}

const handleInput = () => {
  // 防抖搜索
  if (searchTimeout.value) {
    clearTimeout(searchTimeout.value)
  }
  searchTimeout.value = window.setTimeout(() => {
    loadItems(true)
  }, 300)
}

const handleClear = () => {
  keyword.value = ''
  loadItems(true)
}

const handleCategoryChange = () => {
  loadItems(true)
}

const handleSortChange = (value: string) => {
  sortBy.value = value
  loadItems(true)
}

const onLoad = () => {
  loadItems()
}

const onRefresh = async () => {
  await loadItems(true)
  refreshing.value = false
}

const goDetail = (id: number) => {
  router.push({ name: 'ItemDetail', params: { id } })
}

const handleImageError = (event: Event) => {
  const target = event.target as HTMLImageElement
  target.src = '/vite.svg'
}

// 辅助函数
const getCampusText = (campusArea: string) => {
  return campusArea === 'HIGHER' ? '高要校区' : '鼎湖校区'
}

const getRentalTypeText = (rentalType: string) => {
  const map: Record<string, string> = {
    DAILY: '日租',
    WEEKLY: '周租',
    MONTHLY: '月租',
    LONG_TERM: '长期'
  }
  return map[rentalType] || rentalType
}

onMounted(() => {
  loadCategories()
  loadItems()
})

// 监听搜索参数变化
watch([keyword, currentCategory, sortBy], () => {
  // 这些变化已经在各自的处理函数中处理
})
</script>

<style scoped>
.home {
  background-color: var(--background-light);
  min-height: 100vh;
  padding-bottom: 60px;
}

.search-bar {
  padding: 12px 16px;
  background-color: var(--primary-color);
  position: sticky;
  top: 0;
  z-index: 10;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.category-tabs {
  background-color: var(--background-white);
  margin-bottom: 8px;
  position: sticky;
  top: 56px;
  z-index: 5;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

/* 排序栏 */
.sort-bar {
  background-color: var(--background-white);
  padding: 8px 16px;
  margin-bottom: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  display: flex;
  gap: 8px;
  overflow-x: auto;
  white-space: nowrap;
  -webkit-overflow-scrolling: touch;
}

.sort-bar::-webkit-scrollbar {
  display: none;
}

.sort-bar .van-button {
  flex-shrink: 0;
  border-radius: 16px;
}

.item-list {
  padding: 0 16px;
}

.item-card {
  display: flex;
  background-color: var(--background-white);
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  margin-bottom: 12px;
  overflow: hidden;
  transition: all 0.3s ease;
  cursor: pointer;
}

.item-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.item-image {
  width: 120px;
  height: 120px;
  position: relative;
  overflow: hidden;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.item-card:hover .item-image img {
  transform: scale(1.05);
}

.status-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
  color: white;
}

.status-badge.renting {
  background-color: var(--danger-color);
}

.item-info {
  flex: 1;
  padding: 12px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.item-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 8px 0;
  line-height: 1.3;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
}

.item-desc {
  font-size: 14px;
  color: var(--text-secondary);
  margin: 0 0 8px 0;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  flex: 1;
}

.item-meta {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
}

.item-campus, .item-rental-type {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
  background-color: var(--primary-light);
  color: var(--primary-color);
}

.item-stats {
  display: flex;
  gap: 12px;
  margin-bottom: 8px;
  font-size: 12px;
  color: var(--text-tertiary);
}

.item-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.item-price {
  font-size: 16px;
  font-weight: 600;
  color: var(--danger-color);
}

.item-deposit {
  font-size: 12px;
  color: var(--text-tertiary);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .search-bar {
    padding: 8px 12px;
  }
  
  .filter-bar {
    padding: 8px 12px;
  }
  
  .item-list {
    padding: 0 12px;
  }
  
  .item-image {
    width: 100px;
    height: 100px;
  }
  
  .item-title {
    font-size: 14px;
  }
  
  .item-desc {
    font-size: 12px;
  }
  
  .item-price {
    font-size: 14px;
  }
}

/* 加载动画 */
@keyframes pulse {
  0% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
  100% {
    opacity: 1;
  }
}

.van-loading__text {
  color: var(--text-tertiary);
}

/* 空状态 */
.van-empty {
  padding: 60px 0;
}

.van-empty__image {
  width: 120px;
  height: 120px;
}

.van-empty__text {
  color: var(--text-tertiary);
  font-size: 14px;
}

/* 下拉菜单 */
.van-dropdown-menu {
  flex: 1;
  margin-left: 12px;
}

.van-dropdown-item {
  font-size: 14px;
}

/* 骨架屏样式 */
.skeleton {
  opacity: 0.7;
  animation: skeleton-loading 1.5s ease-in-out infinite;
}

.skeleton-image {
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
}

.skeleton-title {
  width: 80%;
  height: 16px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
  border-radius: 4px;
  margin-bottom: 8px;
}

.skeleton-desc {
  width: 100%;
  height: 14px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
  border-radius: 4px;
  margin-bottom: 8px;
}

.skeleton-meta {
  width: 60%;
  height: 12px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
  border-radius: 4px;
  margin-bottom: 8px;
}

.skeleton-footer {
  width: 100%;
  height: 16px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
  border-radius: 4px;
}

@keyframes skeleton-loading {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}

/* 浮动发布按钮 */
.fab-container {
  position: fixed;
  bottom: calc(70px + env(safe-area-inset-bottom, 0));
  right: 20px;
  z-index: 101;
}

.publish-fab {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  background-color: var(--primary-color);
  border: none;
}

.publish-fab:active {
  transform: scale(0.95);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .fab-container {
    bottom: calc(60px + env(safe-area-inset-bottom, 0));
    right: 16px;
  }
  
  .publish-fab {
    width: 50px;
    height: 50px;
    font-size: 20px;
  }
}
</style>