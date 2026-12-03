// 全局业务类型定义，与后端 VO/DTO 字段对齐

export interface Result<T> {
  code: number
  message: string
  data: T
  timestamp: number
}

export interface PageResult<T> {
  records: T[]
  total: number
  page: number
  size: number
  pages: number
}

export interface UserInfo {
  id: number
  username: string
  nickname?: string
  email?: string
  role: 'USER' | 'ADMIN'
  roleText?: string
  status: number
  createTime?: string
}

export interface LoginResult {
  token: string
  tokenName: string
  user: UserInfo
}

export interface LoginForm {
  username: string
  password: string
}

export interface RegisterForm {
  username: string
  password: string
  nickname?: string
  email?: string
}

export interface TaskVO {
  id: number
  userId: number
  username?: string
  title: string
  description?: string
  dueDate?: string
  priority: number
  priorityText?: string
  status: number
  statusText?: string
  createTime?: string
}

export interface TaskForm {
  title: string
  description?: string
  dueDate?: string
  priority: number
  status: number
}

export interface TaskQuery {
  page: number
  size: number
  status?: number
  priority?: number
  keyword?: string
  sortField?: 'createTime' | 'dueDate'
  sortOrder?: 'asc' | 'desc'
}

export interface UserStatVO {
  userId: number
  username: string
  nickname?: string
  role: string
  status: number
  total: number
  completed: number
  completionRate: number
}

export interface UserDetailVO {
  userId: number
  username: string
  nickname?: string
  email?: string
  role: string
  roleText?: string
  status: number
  statusText?: string
  createTime?: string
  total: number
  completed: number
  completionRate: number
}
