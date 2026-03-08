/**
 * 用户状态管理
 * 提供用户登录状态、个人信息的管理和持久化
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

/**
 * 用户信息类型定义
 */
export interface UserInfo {
  id: number           // 用户ID
  username: string     // 用户名
  nickname: string     // 昵称
  role: number         // 角色（1: 普通用户, 2: 管理员）
  avatarUrl?: string   // 头像URL
  phone?: string       // 手机号
  email?: string       // 邮箱
  college?: string     // 学院
  major?: string       // 专业
}

/**
 * 角色类型
 */
export type RoleType = 'USER' | 'ADMIN'

/**
 * 用户状态存储
 * @returns 用户状态和操作方法
 */
export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref<string>(localStorage.getItem('token') || '')
  const initUserInfo = (): UserInfo | null => {
    try {
      const stored = localStorage.getItem('userInfo')
      return stored ? JSON.parse(stored) : null
    } catch (error) {
      console.error('解析用户信息失败:', error)
      return null
    }
  }
  const userInfo = ref<UserInfo | null>(initUserInfo())
  const role = ref<RoleType>(localStorage.getItem('role') as RoleType || 'USER')

  // 计算属性
  const isLoggedIn = computed(() => !!token.value) // 是否已登录
  const isAdmin = computed(() => role.value === 'ADMIN') // 是否为管理员
  const userId = computed(() => userInfo.value?.id || 0) // 用户ID
  const userNickname = computed(() => userInfo.value?.nickname || '未登录') // 用户昵称

  /**
   * 设置认证令牌
   * @param newToken - 新的认证令牌
   */
  function setToken(newToken: string) {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  /**
   * 设置用户信息
   * @param info - 用户信息
   */
  function setUserInfo(info: UserInfo) {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
    const userRole: RoleType = info.role === 2 ? 'ADMIN' : 'USER'
    role.value = userRole
    localStorage.setItem('role', userRole)
  }

  /**
   * 更新用户信息
   * @param partial - 部分用户信息
   */
  function updateUserInfo(partial: Partial<UserInfo>) {
    if (userInfo.value) {
      userInfo.value = { ...userInfo.value, ...partial }
      localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    }
  }

  /**
   * 退出登录
   * 清除所有用户相关的状态和本地存储
   */
  function logout() {
    token.value = ''
    userInfo.value = null
    role.value = 'USER'
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    localStorage.removeItem('role')
    localStorage.removeItem('username') // 清除记住的用户名
  }

  return {
    // 状态
    token,
    userInfo,
    role,
    // 计算属性
    isLoggedIn,
    isAdmin,
    userId,
    userNickname,
    // 方法
    setToken,
    setUserInfo,
    updateUserInfo,
    logout
  }
})