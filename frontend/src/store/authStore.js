import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

/**
 * 身份驗證 Store（Pinia）。
 * 保存 JWT Token 與使用者基本資訊至 localStorage，
 * 重新整理頁面後仍維持登入狀態。
 */
export const useAuthStore = defineStore('auth', () => {
  const token    = ref(localStorage.getItem('token')    || '')
  const userId   = ref(localStorage.getItem('userId')   || null)
  const userName = ref(localStorage.getItem('userName') || '')

  const isLoggedIn = computed(() => !!token.value)

  function setAuth(data) {
    token.value    = data.token
    userId.value   = data.userId
    userName.value = data.userName
    localStorage.setItem('token',    data.token)
    localStorage.setItem('userId',   data.userId)
    localStorage.setItem('userName', data.userName)
  }

  function logout() {
    token.value    = ''
    userId.value   = null
    userName.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('userId')
    localStorage.removeItem('userName')
  }

  return { token, userId, userName, isLoggedIn, setAuth, logout }
})
