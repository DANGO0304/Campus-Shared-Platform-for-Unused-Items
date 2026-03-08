<template>
  <div class="item-audit">
    <!-- 顶部导航栏 -->
    <TopNav title="物品审核" @click-left="goBack" />
    
    <!-- 标签页 -->
    <van-tabs v-model:active="currentTab" @change="handleTabChange" class="audit-tabs">
      <van-tab title="待审核" name="pending" />
      <van-tab title="已审核" name="audited" />
    </van-tabs>

    <!-- 搜索栏 -->
    <div class="search-container">
      <van-search 
        v-model="keyword" 
        placeholder="搜索物品标题" 
        @search="handleSearch"
        @focus="isSearchFocused = true"
        @blur="isSearchFocused = false"
        class="search-input"
      />
    </div>

    <!-- 物品列表 -->
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh" class="refresh-container">
      <van-list 
        v-model:loading="loading" 
        :finished="finished" 
        finished-text="没有更多了" 
        @load="onLoad"
        class="item-list"
      >
        <!-- 物品卡片 -->
        <van-card 
          v-for="item in list" 
          :key="item.id" 
          :title="item.title" 
          :price="`¥${item.pricePerUnit}/天`"
          :thumb="getImageUrl(item.mainImage)" 
          :desc="`发布者：${item.owner?.nickname || '未知用户'}`"
          @click="goDetail(item.id)" 
          class="item-card"
        >
          <!-- 标签 -->
          <template #tags>
            <van-tag :type="item.isVerified ? 'success' : 'warning'" class="status-tag">
              {{ item.isVerified ? '已通过' : '待审核' }}
            </van-tag>
            <van-tag v-if="item.category" class="category-tag">
              {{ item.category.name }}
            </van-tag>
          </template>
          
          <!-- 底部操作 -->
          <template #footer>
            <div class="item-footer">
              <span class="publish-time">{{ formatDate(item.createTime) }}</span>
              <van-button 
                v-if="!item.isVerified" 
                size="mini" 
                type="primary" 
                @click.stop="goDetail(item.id)"
                class="audit-button"
              >
                审核
              </van-button>
            </div>
          </template>
        </van-card>
        
        <!-- 空状态 -->
        <van-empty 
          v-if="list.length === 0 && !loading" 
          description="暂无物品"
          image-size="120"
          class="empty-state"
        />
      </van-list>
    </van-pull-refresh>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import TopNav from '@/components/TopNav.vue'
import { adminGetItems } from '@/api/admin'
import type { ItemSimpleResponse } from '@/api/item'
import { getImageUrl } from '@/utils/image'

const router = useRouter()
const goBack = () => router.back()

// 状态管理
const currentTab = ref('pending')
const keyword = ref('')
const list = ref<ItemSimpleResponse[]>([])
const page = ref(1)
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)
const isSearchFocused = ref(false)

// 加载物品数据
const loadItems = async (reset = false) => {
  if (reset) {
    page.value = 1
    finished.value = false
    list.value = []
  }
  if (finished.value || loading.value) return
  
  loading.value = true
  try {
    // 构建请求参数，尝试不同的参数格式
    const params = {
      keyword: keyword.value,
      verified: currentTab.value === 'pending' ? false : true,
      pageNum: page.value,
      pageSize: 10
    }
    
    console.log('请求参数:', params)
    const data = await adminGetItems(params)
    console.log('响应数据:', data)
    
    // 处理响应数据
    if (data && typeof data === 'object') {
      if (reset) {
        list.value = data.records || []
      } else {
        list.value.push(...(data.records || []))
      }
      page.value++
      if (page.value > (data.pages || 1)) finished.value = true
    } else {
      console.error('响应数据格式错误:', data)
      showToast({
        message: '数据格式错误',
        type: 'fail'
      })
    }
  } catch (error) {
    console.error('加载物品失败:', error)
    showToast({
      message: '加载失败，请稍后重试',
      type: 'fail'
    })
  } finally {
    loading.value = false
  }
}

// 事件处理
const handleTabChange = () => loadItems(true)
const handleSearch = () => loadItems(true)
const onLoad = () => loadItems()
const onRefresh = async () => {
  await loadItems(true)
  refreshing.value = false
}
const goDetail = (id: number) => router.push(`/admin/item/${id}`)

// 工具函数
const formatDate = (dateString: string) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 组件挂载时加载数据
onMounted(() => {
  loadItems(true)
})
</script>

<style scoped>
.item-audit {
  background-color: #f5f5f5;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* 标签页样式 */
.audit-tabs {
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

/* 搜索栏样式 */
.search-container {
  padding: 12px;
  background-color: #fff;
  margin-bottom: 8px;
}

.search-input {
  --van-search-left-icon-color: #999;
  --van-search-field-background: #f5f5f5;
  --van-search-text-color: #333;
}

/* 刷新容器 */
.refresh-container {
  flex: 1;
  overflow: auto;
}

/* 物品列表 */
.item-list {
  padding-bottom: 20px;
}

/* 物品卡片 */
.item-card {
  margin: 12px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  background-color: #fff;
}

.item-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

/* 标签样式 */
.status-tag {
  margin-right: 8px;
}

.category-tag {
  background-color: #f0f0f0;
  color: #666;
}

/* 底部操作 */
.item-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
  margin-top: 8px;
}

.publish-time {
  font-size: 12px;
  color: #999;
}

.audit-button {
  border-radius: 4px;
}

/* 空状态 */
.empty-state {
  margin-top: 60px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .item-card {
    margin: 8px;
    border-radius: 8px;
  }
  
  .search-container {
    padding: 8px;
  }
  
  .empty-state {
    margin-top: 40px;
  }
}
</style>