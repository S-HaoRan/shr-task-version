import request from '@/utils/request'
import type { PageResult, TaskVO } from '@/types'

export interface UserQuery {
  page: number
  size: number
  keyword?: string
  status?: number
  role?: string
}

export interface AdminTaskQuery {
  page: number
  size: number
  userId?: number
  status?: number
  keyword?: string
}

// 用户及任务统计（后端返回 UserStatVO，这里以 any 结构直接消费）
export function listUserStats(params: UserQuery): Promise<PageResult<any>> {
  return request.get('/admin/users', { params })
}

export function changeUserStatus(id: number, status: number): Promise<void> {
  return request.put(`/admin/users/${id}/status`, null, { params: { status } })
}

export function listAllTasks(params: AdminTaskQuery): Promise<PageResult<TaskVO>> {
  return request.get('/admin/tasks', { params })
}
