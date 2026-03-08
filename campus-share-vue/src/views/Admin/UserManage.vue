<template>
  <div class="user-manage">
    <!-- 顶部导航栏 -->
    <TopNav title="用户管理" @click-left="goBack" />
    <van-search v-model="keyword" placeholder="用户名/昵称/学号" @search="handleSearch" />
    <van-tabs v-model:active="currentStatus" @change="handleStatusChange">
      <van-tab title="全部" name="ALL" />
      <van-tab title="正常" name="ACTIVE" />
      <van-tab title="冻结" name="FROZEN" />
      <van-tab title="注销" name="DELETED" />
    </van-tabs>

    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list
        v-model:loading="loading"
        :finished="finished"
        finished-text="没有更多了"
        @load="onLoad"
      >
        <van-cell
          v-for="user in list"
          :key="user.id"
          :title="user.nickname"
          :label="`${user.username} (${user.studentId})`"
        >
          <template #icon>
            <img :src="user.avatarUrl || '/static/default-avatar.png'" class="avatar" />
          </template>
          <template #extra>
            <van-tag :type="getStatusTag(user.status)">{{ getStatusText(user.status) }}</van-tag>
          </template>
          <template #right-icon>
            <div class="actions">
              <van-button
                v-if="user.status === 'ACTIVE'"
                size="mini"
                type="warning"
                @click="freezeUser(user.id)"
              >
                冻结
              </van-button>
              <van-button
                v-else-if="user.status === 'FROZEN'"
                size="mini"
                type="primary"
                @click="unfreezeUser(user.id)"
              >
                解冻
              </van-button>
              <van-button size="mini" type="default" @click="resetPassword(user.id)">重置密码</van-button>
            </div>
          </template>
        </van-cell>
      </van-list>
    </van-pull-refresh>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { showConfirmDialog, showToast } from 'vant'
import { adminGetUsers, adminUpdateUserStatus, adminResetPassword } from '@/api/admin'
import TopNav from '@/components/TopNav.vue'

const router = useRouter()
const goBack = () => router.back()

const keyword = ref('')
const currentStatus = ref('ALL')
const list = ref<any[]>([])
const page = ref(1)
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)

const loadUsers = async (reset = false) => {
  if (reset) {
    page.value = 1
    finished.value = false
    list.value = []
  }
  if (finished.value) return
  loading.value = true
  try {
    const params: any = {
      keyword: keyword.value,
      page: page.value,
      size: 10
    }
    if (currentStatus.value !== 'ALL') {
      params.status = currentStatus.value === 'ACTIVE' ? 1 : currentStatus.value === 'FROZEN' ? 2 : 3
    }
    const data = await adminGetUsers(params)
    if (reset) {
      list.value = data.records
    } else {
      list.value.push(...data.records)
    }
    page.value++
    if (page.value > data.pages) finished.value = true
  } catch (error) {
    showToast('加载失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => loadUsers(true)
const handleStatusChange = () => loadUsers(true)
const onLoad = () => loadUsers()
const onRefresh = async () => {
  await loadUsers(true)
  refreshing.value = false
}

const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    ACTIVE: '正常',
    FROZEN: '冻结',
    DELETED: '注销'
  }
  return map[status] || status
}
const getStatusTag = (status: string) => {
  const map: Record<string, 'primary' | 'success' | 'warning' | 'danger' | 'default'> = {
    ACTIVE: 'success',
    FROZEN: 'warning',
    DELETED: 'danger'
  }
  return map[status] || 'default'
}

const freezeUser = (userId: number) => {
  showConfirmDialog({
    title: '提示',
    message: '确定冻结该用户吗？'
  }).then(async () => {
    await adminUpdateUserStatus({ userId, status: 2, reason: '管理员冻结' })
    showToast('已冻结')
    loadUsers(true)
  })
}
const unfreezeUser = (userId: number) => {
  showConfirmDialog({
    title: '提示',
    message: '确定解冻该用户吗？'
  }).then(async () => {
    await adminUpdateUserStatus({ userId, status: 1, reason: '管理员解冻' })
    showToast('已解冻')
    loadUsers(true)
  })
}
const resetPassword = (userId: number) => {
  showConfirmDialog({
    title: '提示',
    message: '确定重置该用户密码为123456吗？'
  }).then(async () => {
    await adminResetPassword(userId, '123456')
    showToast('密码已重置')
  })
}
</script>

<style scoped>
.user-manage {
  background-color: #f5f5f5;
  min-height: 100vh;
}
.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  margin-right: 12px;
}
.actions {
  display: flex;
  gap: 4px;
}
</style>