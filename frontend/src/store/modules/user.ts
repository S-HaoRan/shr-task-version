import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as authApi from '@/api/auth'
import { getToken, setToken, removeToken } from '@/utils/auth'
import type { LoginForm, UserInfo } from '@/types'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(getToken())
  const userInfo = ref<UserInfo | null>(null)

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.role === 'ADMIN')

  async function login(form: LoginForm) {
    const res = await authApi.login(form)
    token.value = res.token
    setToken(res.token)
    userInfo.value = res.user
    return res
  }

  async function fetchUserInfo() {
    const user = await authApi.getCurrentUser()
    userInfo.value = user
    return user
  }

  async function logout() {
    try {
      await authApi.logout()
    } finally {
      resetState()
    }
  }

  function resetState() {
    token.value = ''
    userInfo.value = null
    removeToken()
  }

  return { token, userInfo, isLoggedIn, isAdmin, login, fetchUserInfo, logout, resetState }
})
