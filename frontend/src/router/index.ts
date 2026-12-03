import { createRouter, createWebHashHistory, type RouteRecordRaw } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getToken } from '@/utils/auth'
import { useUserStore } from '@/store/modules/user'
import Layout from '@/layout/index.vue'

/**
 * 按角色返回落地页：管理员没有「我的任务」入口，默认进入用户统计；
 * 普通用户默认进入我的任务。
 */
function homePath(role?: string): string {
  return role === 'ADMIN' ? '/admin/users' : '/tasks'
}

/**
 * 路由元信息约定：
 *  requiresAuth: 是否需要登录
 *  roles: 允许访问的角色（不写表示登录即可）
 */
const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/login/register.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/tasks',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'tasks',
        name: 'MyTasks',
        component: () => import('@/views/task/index.vue'),
        meta: { title: '我的任务', icon: 'List', requiresAuth: true }
      },
      {
        path: 'admin/users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/users.vue'),
        meta: { title: '用户统计', icon: 'User', requiresAuth: true, roles: ['ADMIN'] }
      },
      {
        path: 'admin/tasks',
        name: 'AdminTasks',
        component: () => import('@/views/admin/tasks.vue'),
        meta: { title: '全站任务', icon: 'Files', requiresAuth: true, roles: ['ADMIN'] }
      }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

// 全局前置守卫：未登录跳转登录页；已登录访问登录页跳首页；角色不符拦截
router.beforeEach(async (to) => {
  const userStore = useUserStore()
  const token = getToken()

  if (to.meta.requiresAuth === false) {
    // 已登录用户不应停留在登录/注册页
    if (token && (to.name === 'Login' || to.name === 'Register')) {
      return { path: '/' }
    }
    return true
  }

  // 需要登录
  if (!token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  // 有 token 但用户信息未加载（刷新页面场景），补拉一次
  if (!userStore.userInfo) {
    try {
      await userStore.fetchUserInfo()
    } catch {
      userStore.resetState()
      return { path: '/login', query: { redirect: to.fullPath } }
    }
  }

  // 角色校验
  const roles = to.meta.roles as string[] | undefined
  if (roles && roles.length > 0) {
    if (!userStore.userInfo || !roles.includes(userStore.userInfo.role)) {
      ElMessage.error('没有权限访问该页面')
      return { path: homePath(userStore.userInfo?.role) }
    }
  }

  // 管理员没有「我的任务」页面，访问 /tasks（含根路径重定向而来的）时改落到用户统计
  if (to.path === '/tasks' && userStore.userInfo?.role === 'ADMIN') {
    return { path: '/admin/users', replace: true }
  }
  return true
})

export default router
