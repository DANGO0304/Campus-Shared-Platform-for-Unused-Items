import { useUserStore } from '@/store/user'

export const checkLogin = (): boolean => {
  const userStore = useUserStore()
  if (!userStore.isLoggedIn) {
    // 可以跳转到登录页，但这里只返回状态，由调用者处理
    return false
  }
  return true
}

export const checkAdmin = (): boolean => {
  const userStore = useUserStore()
  return userStore.isAdmin
}