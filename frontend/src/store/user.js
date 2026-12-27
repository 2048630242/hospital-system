import { defineStore } from 'pinia'
import { ref } from 'vue'

// 用户状态：登录信息持久化到 localStorage
export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const role = ref(localStorage.getItem('role') || '')
  const name = ref(localStorage.getItem('name') || '')
  const username = ref(localStorage.getItem('username') || '')

  function setLogin(data) {
    token.value = data.token
    role.value = data.role
    name.value = data.name || ''
    username.value = data.username || ''
    localStorage.setItem('token', data.token)
    localStorage.setItem('role', data.role)
    localStorage.setItem('name', data.name || '')
    localStorage.setItem('username', data.username || '')
  }

  function logout() {
    token.value = ''
    role.value = ''
    name.value = ''
    username.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('role')
    localStorage.removeItem('name')
    localStorage.removeItem('username')
  }

  return { token, role, name, username, setLogin, logout }
})
