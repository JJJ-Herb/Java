import { request } from '@/utils/request'
import type { LoginData } from '@/types/api'

export function login(body: { username: string; password: string }) {
  return request.post<unknown, LoginData>('/api/auth/login', body)
}

export function register(body: { username: string; password: string; realName?: string }) {
  return request.post<unknown, LoginData>('/api/auth/register', body)
}
