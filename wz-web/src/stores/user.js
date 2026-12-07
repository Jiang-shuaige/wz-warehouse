import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, getCurrentUser } from '@/api/auth'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  // state
  const currentUser = ref(null)
  const token = ref(localStorage.getItem('wz_token') || '')

  // getters
  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => currentUser.value?.role === 'admin')
  const username = computed(() => currentUser.value?.username || '')
  const realName = computed(() => currentUser.value?.realName || '')
  // 兼容 router 中对 userInfo 的引用
  const userInfo = computed(() => currentUser.value)

  // actions
  async function login(username, password) {
    const res = await loginApi({ username, password })
    const data = res.data || res
    token.value = data.token
    localStorage.setItem('wz_token', data.token)
    await fetchUser()
    return data
  }

  function logout() {
    currentUser.value = null
    token.value = ''
    localStorage.removeItem('wz_token')
    router.push('/login')
  }

  async function fetchUser() {
    try {
      const res = await getCurrentUser()
      currentUser.value = res.data || res
    } catch {
      currentUser.value = null
    }
  }

  async function initFromStorage() {
    if (token.value) {
      await fetchUser()
    }
  }

  return {
    currentUser,
    token,
    isLoggedIn,
    isAdmin,
    username,
    realName,
    userInfo,
    login,
    logout,
    fetchUser,
    initFromStorage
  }
})
