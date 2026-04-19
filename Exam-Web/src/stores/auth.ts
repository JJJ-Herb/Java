import { defineStore } from 'pinia'
import { login as loginApi, register as registerApi } from '@/api/auth'
import {
  clearAuthStorage,
  getStoredToken,
  getStoredUser,
  setStoredToken,
  setStoredUser,
  type StoredUser,
} from '@/utils/storage'
import type { LoginData, Role } from '@/types/api'

export const useAuthStore = defineStore('auth', {
  state: (): { token: string; user: StoredUser | null } => ({
    token: getStoredToken(),
    user: getStoredUser(),
  }),
  getters: {
    isLoggedIn: (s) => !!s.token,
    role: (s): Role | undefined => (s.user?.role as Role) || undefined,
    isManager: (s) => s.user?.role === 'MANAGER',
  },
  actions: {
    applyLoginData(data: LoginData) {
      this.token = data.token
      this.user = {
        userId: data.userId,
        username: data.username,
        realName: data.realName,
        role: data.role,
      }
      setStoredToken(data.token)
      setStoredUser(this.user)
    },
    async login(username: string, password: string) {
      const data = await loginApi({ username, password })
      this.applyLoginData(data)
    },
    async register(username: string, password: string, realName?: string) {
      const data = await registerApi({
        username,
        password,
        ...(realName?.trim() ? { realName: realName.trim() } : {}),
      })
      this.applyLoginData(data)
    },
    logout() {
      this.token = ''
      this.user = null
      clearAuthStorage()
    },
  },
})
