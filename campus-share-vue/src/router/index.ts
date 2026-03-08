import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/store/user'

// 路由元信息类型
export interface RouteMeta {
  requiresAuth: boolean
  requiresAdmin?: boolean
  title?: string
}

// 扩展RouteRecordRaw类型
type AppRouteRecordRaw = RouteRecordRaw & {
  meta: RouteMeta
  children?: AppRouteRecordRaw[]
}

const routes: AppRouteRecordRaw[] = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { requiresAuth: false, title: '首页' }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { requiresAuth: false, title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { requiresAuth: false, title: '注册' }
  },
  {
    path: '/forget-password',
    name: 'ForgetPassword',
    component: () => import('@/views/ForgetPassword.vue'),
    meta: { requiresAuth: false, title: '忘记密码' }
  },
  {
    path: '/change-password',
    name: 'ChangePassword',
    component: () => import('@/views/ChangePassword.vue'),
    meta: { requiresAuth: true, title: '修改密码' }
  },
  {
    path: '/item/:id',
    name: 'ItemDetail',
    component: () => import('@/views/ItemDetail.vue'),
    meta: { requiresAuth: false, title: '物品详情' }
  },
  {
    path: '/item/publish',
    name: 'ItemPublish',
    component: () => import('@/views/PublishItem.vue'),
    meta: { requiresAuth: true, title: '发布物品' }
  },
  {
    path: '/item/edit/:id',
    name: 'ItemEdit',
    component: () => import('@/views/ItemEdit.vue'),
    meta: { requiresAuth: true, title: '编辑物品' }
  },
  {
    path: '/my-items',
    name: 'MyItems',
    component: () => import('@/views/MyItems.vue'),
    meta: { requiresAuth: true, title: '我的物品' }
  },
  {
    path: '/favorites',
    name: 'Favorites',
    component: () => import('@/views/Favorites.vue'),
    meta: { requiresAuth: true, title: '我的收藏' }
  },
  {
    path: '/orders',
    name: 'OrderList',
    component: () => import('@/views/OrderList.vue'),
    meta: { requiresAuth: true, title: '我的订单' }
  },
  {
    path: '/order/:id',
    name: 'OrderDetail',
    component: () => import('@/views/OrderDetail.vue'),
    meta: { requiresAuth: true, title: '订单详情' }
  },
  {
    path: '/order/create/:itemId',
    name: 'OrderCreate',
    component: () => import('@/views/OrderCreate.vue'),
    meta: { requiresAuth: true, title: '创建订单' }
  },
  {
    path: '/order/evaluate/:orderId',
    name: 'OrderEvaluate',
    component: () => import('@/views/OrderEvaluate.vue'),
    meta: { requiresAuth: true, title: '评价订单' }
  },
  {
    path: '/messages',
    name: 'MessageList',
    component: () => import('@/views/MessageList.vue'),
    meta: { requiresAuth: true, title: '消息' }
  },
  {
    path: '/chat',
    name: 'Chat',
    component: () => import('@/views/Chat.vue'),
    meta: { requiresAuth: true, title: '聊天' },
    props: (route) => ({ 
      userId: route.query.userId as string, 
      orderId: route.query.orderId as string 
    })
  },
  {
    path: '/profile',
    name: 'UserProfile',
    component: () => import('@/views/UserProfile.vue'),
    meta: { requiresAuth: true, title: '个人资料' }
  },
  {
    path: '/realname',
    name: 'RealName',
    component: () => import('@/views/RealName.vue'),
    meta: { requiresAuth: true, title: '实名认证' }
  },
  {
    path: '/credit',
    name: 'Credit',
    component: () => import('@/views/Credit.vue'),
    meta: { requiresAuth: true, title: '信用评分' }
  },
  {
    path: '/settings',
    name: 'Settings',
    component: () => import('@/views/Settings.vue'),
    meta: { requiresAuth: true, title: '设置' }
  },
  {
    path: '/account',
    name: 'AccountIndex',
    component: () => import('@/views/AccountIndex.vue'),
    meta: { requiresAuth: true, title: '账户管理' }
  },
  {
    path: '/account/operate',
    name: 'AccountOperate',
    component: () => import('@/views/AccountOperate.vue'),
    meta: { requiresAuth: true, title: '账户操作' }
  },
  {
    path: '/account/transactions',
    name: 'Transactions',
    component: () => import('@/views/AccountTransactions.vue'),
    meta: { requiresAuth: true, title: '交易记录' }
  },
  {
    path: '/account/set-pay-password',
    name: 'SetPayPassword',
    component: () => import('@/views/SetPayPassword.vue'),
    meta: { requiresAuth: true, title: '设置支付密码' }
  },
  // 管理员路由
  {
    path: '/admin',
    name: 'AdminHome',
    component: () => import('@/views/Admin/AdminHome.vue'),
    meta: { requiresAuth: true, requiresAdmin: true, title: '管理后台' }
  },
  {
    path: '/admin/dashboard',
    name: 'Dashboard',
    component: () => import('@/views/Admin/Dashboard.vue'),
    meta: { requiresAuth: true, requiresAdmin: true, title: '仪表盘' }
  },
  {
    path: '/admin/users',
    name: 'UserManage',
    component: () => import('@/views/Admin/UserManage.vue'),
    meta: { requiresAuth: true, requiresAdmin: true, title: '用户管理' }
  },
  {
    path: '/admin/items',
    name: 'ItemAudit',
    component: () => import('@/views/Admin/ItemAudit.vue'),
    meta: { requiresAuth: true, requiresAdmin: true, title: '物品审核' }
  },
  {
    path: '/admin/item/:id',
    name: 'AdminItemDetail',
    component: () => import('@/views/Admin/ItemDetail.vue'),
    meta: { requiresAuth: true, requiresAdmin: true, title: '物品详情' }
  },
  {
    path: '/admin/complaints',
    name: 'Complaint',
    component: () => import('@/views/Admin/Complaint.vue'),
    meta: { requiresAuth: true, requiresAdmin: true, title: '投诉管理' }
  },
  // 测试页面
  {
    path: '/test-image',
    name: 'TestImage',
    component: () => import('@/views/TestImage.vue'),
    meta: { requiresAuth: false, title: '测试图片' }
  },
  // 404
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    redirect: '/',
    meta: { requiresAuth: false, title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(_to, _from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    } else {
      return { top: 0 }
    }
  }
})

router.beforeEach((to, _from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 校园共享平台` : '校园共享平台'
  
  const userStore = useUserStore()
  
  // 检查权限
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next('/login')
  } else if (to.meta.requiresAdmin && !userStore.isAdmin) {
    next('/')
  } else {
    next()
  }
})

export default router