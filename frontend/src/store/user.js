import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, getUserInfo } from '@/api/user'
import { adminLogin, getAdminInfo } from '@/api/admin'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))
  const isAdmin = ref(localStorage.getItem('isAdmin') === 'true')

  const isLoggedIn = computed(() => !!token.value)

  function setToken(newToken) {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  function setUserInfo(info) {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  function setIsAdmin(value) {
    isAdmin.value = value
    localStorage.setItem('isAdmin', value.toString())
  }

  async function userLogin(loginForm) {
    const res = await login(loginForm)
    setToken(res.data.token)
    setUserInfo(res.data)
    setIsAdmin(false)
    return res
  }

  async function adminLoginFn(loginForm) {
    const res = await adminLogin(loginForm)
    setToken(res.data.token)
    setUserInfo(res.data)
    setIsAdmin(true)
    return res
  }

  async function fetchUserInfo() {
    if (isAdmin.value) {
      const res = await getAdminInfo()
      setUserInfo(res.data)
      return res
    } else {
      const res = await getUserInfo()
      setUserInfo(res.data)
      return res
    }
  }

  function logout() {
    token.value = ''
    userInfo.value = {}
    isAdmin.value = false
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    localStorage.removeItem('isAdmin')
  }

  return {
    token,
    userInfo,
    isAdmin,
    isLoggedIn,
    setToken,
    setUserInfo,
    setIsAdmin,
    userLogin,
    adminLoginFn,
    fetchUserInfo,
    logout
  }
})
