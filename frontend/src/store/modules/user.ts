import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as authApi from '@/api/auth'
import { getToken, setToken, removeToken } from '@/utils/auth'
import type { LoginForm, UserInfo } from '@/types'

export const useUserStore = defineStore('user', () => {
  // ---- State ----
  const token = ref<string>(getToken())
  const userInfo = ref<UserInfo | null>(null)

  // ---- Getters ----
  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.role === 'ADMIN')

  /** 登录：调用接口、持久化 token、缓存用户信息 */
  async function login(form: LoginForm) {
    const res = await authApi.login(form)
    token.value = res.token
    setToken(res.token)
    userInfo.value = res.user
    return res
  }

  /** 拉取当前用户信息（页面刷新后从后端恢复用户态） */
  async function fetchUserInfo() {
    const user = await authApi.getCurrentUser()
    userInfo.value = user
    return user
  }

  /** 登出：无论接口是否成功都清理本地状态 */
  async function logout() {
    try {
      await authApi.logout()
    } finally {
      resetState()
    }
  }

  /** 重置内存状态与本地 token */
  function resetState() {
    token.value = ''
    userInfo.value = null
    removeToken()
  }

  return { token, userInfo, isLoggedIn, isAdmin, login, fetchUserInfo, logout, resetState }
})
