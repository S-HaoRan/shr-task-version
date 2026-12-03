import request from '@/utils/request'
import type { LoginResult, LoginForm, RegisterForm, UserInfo } from '@/types'

/** 登录：成功返回 token 与用户信息 */
export function login(data: LoginForm): Promise<LoginResult> {
  return request.post('/auth/login', data)
}

/** 注册：仅创建普通用户，返回新用户 ID */
export function register(data: RegisterForm): Promise<number> {
  return request.post('/auth/register', data)
}

/** 退出登录：服务端销毁会话 */
export function logout(): Promise<void> {
  return request.post('/auth/logout')
}

/** 获取当前登录用户信息（刷新页面时用于恢复用户态） */
export function getCurrentUser(): Promise<UserInfo> {
  return request.get('/auth/me')
}
