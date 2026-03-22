import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { User, LoginForm } from '@/types/user'
import { login as loginApi, logout as logoutApi, getUserInfo as getUserInfoApi } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem('token') || '')
  const userInfo = ref<User | null>(null)
  const loading = ref(false)

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => String(userInfo.value?.role) === '1')
  const hasUserInfo = computed(() => !!userInfo.value)

  async function loginAction(form: LoginForm) {
    loading.value = true
    try {
      const res = await loginApi(form)
      token.value = res.data.token
      userInfo.value = res.data.user
      localStorage.setItem('token', res.data.token)
    } finally {
      loading.value = false
    }
  }

  async function logoutAction() {
    try {
      await logoutApi()
    } catch {
    } finally {
      token.value = ''
      userInfo.value = null
      localStorage.removeItem('token')
    }
  }

  async function fetchUserInfo() {
    if (!token.value) return
    loading.value = true
    try {
      const res = await getUserInfoApi()
      userInfo.value = res.data
    } catch {
      token.value = ''
      userInfo.value = null
      localStorage.removeItem('token')
    } finally {
      loading.value = false
    }
  }

  return {
    token,
    userInfo,
    loading,
    isLoggedIn,
    isAdmin,
    hasUserInfo,
    loginAction,
    logoutAction,
    fetchUserInfo
  }
})
