import request from '@/utils/request'
import type { PageResult, TaskVO, UserStatVO, UserDetailVO } from '@/types'

/** 用户列表查询条件 */
export interface UserQuery {
  page: number
  size: number
  keyword?: string
  status?: number
  role?: string
}

/** 全站任务查询条件 */
export interface AdminTaskQuery {
  page: number
  size: number
  userId?: number
  status?: number
  priority?: number
  keyword?: string
  sortField?: 'createTime' | 'dueDate'
  sortOrder?: 'asc' | 'desc'
}

/** 分页查询用户及其任务统计（总数/已完成/完成率），仅管理员可访问 */
export function listUserStats(params: UserQuery): Promise<PageResult<UserStatVO>> {
  return request.get('/admin/users', { params })
}

/** 查看单个用户详情（基本信息 + 任务统计），仅管理员可访问 */
export function getUserDetail(id: number): Promise<UserDetailVO> {
  return request.get(`/admin/users/${id}`)
}

/** 启用/禁用指定用户账号（status: 0-禁用 1-启用） */
export function changeUserStatus(id: number, status: number): Promise<void> {
  return request.put(`/admin/users/${id}/status`, null, { params: { status } })
}

/** 分页查询全站任务（可按用户/状态筛选），仅管理员可访问 */
export function listAllTasks(params: AdminTaskQuery): Promise<PageResult<TaskVO>> {
  return request.get('/admin/tasks', { params })
}
