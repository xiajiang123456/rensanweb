import { defineStore } from 'pinia'
import { ref } from 'vue'

const K = {
  token: 'ninja_hub_token',
  username: 'ninja_hub_username',
  nickname: 'ninja_hub_nickname',
  role: 'ninja_hub_role'
}

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem(K.token) || '')
  const username = ref(localStorage.getItem(K.username) || '')
  const nickname = ref(localStorage.getItem(K.nickname) || '')
  const role = ref(localStorage.getItem(K.role) || '')

  function setLogin(data) {
    token.value = data.token || ''
    username.value = data.username || ''
    nickname.value = data.nickname || data.username || ''
    role.value = data.role || 'USER'
    localStorage.setItem(K.token, token.value)
    localStorage.setItem(K.username, username.value)
    localStorage.setItem(K.nickname, nickname.value)
    localStorage.setItem(K.role, role.value)
  }

  function logout() {
    token.value = ''
    username.value = ''
    nickname.value = ''
    role.value = ''
    Object.values(K).forEach((key) => localStorage.removeItem(key))
  }

  const isAdmin = () => role.value === 'ADMIN'
  const isLogin = () => !!token.value

  return { token, username, nickname, role, setLogin, logout, isAdmin, isLogin }
})
