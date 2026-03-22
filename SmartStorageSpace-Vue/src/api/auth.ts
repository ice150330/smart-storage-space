import request from './index'
import type { User, LoginForm, RegisterForm, AuthResponse } from '@/types/user'

export function login(data: LoginForm) {
  return request<AuthResponse>({
    url: '/auth/login',
    method: 'POST',
    data
  })
}

export function register(data: RegisterForm) {
  return request<AuthResponse>({
    url: '/auth/register',
    method: 'POST',
    data
  })
}

export function logout() {
  return request({
    url: '/auth/logout',
    method: 'POST'
  })
}

export function getUserInfo() {
  return request<User>({
    url: '/auth/info',
    method: 'GET'
  })
}

export function sendVerifyCode(phone: string) {
  return request({
    url: '/auth/send-code',
    method: 'POST',
    data: { phone }
  })
}

export function resetPassword(data: { phone: string; code: string; password: string }) {
  return request({
    url: '/auth/reset-password',
    method: 'POST',
    data
  })
}
