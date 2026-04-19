import { request } from '@/utils/request'
import type { ManagedUser, PageResult, Role } from '@/types/api'

export interface CreateUserRequest {
  username: string
  password: string
  realName?: string
  role?: Role
}

export function fetchUsers(params: {
  current: number
  size: number
  role?: 'MANAGER' | 'EMPLOYEE'
}) {
  return request.get<unknown, PageResult<ManagedUser>>('/api/manager/users', { params })
}

export function createUser(body: CreateUserRequest) {
  return request.post('/api/manager/users', body)
}

export function disableUser(userId: number) {
  return request.delete(`/api/manager/users/${userId}`)
}
