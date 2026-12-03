import request from '@/utils/request'
import type { LoginResult, LoginForm, RegisterForm, UserInfo } from '@/types'

export function login(data: LoginForm): Promise<LoginResult> {
  return request.post('/auth/login', data)
}

export function register(data: RegisterForm): Promise<number> {
  return request.post('/auth/register', data)
}

export function logout(): Promise<void> {
  return request.post('/auth/logout')
}

export function getCurrentUser(): Promise<UserInfo> {
  return request.get('/auth/me')
}
