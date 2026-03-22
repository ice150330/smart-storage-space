import request from './index'
import type { User, UpdateUserParams, UserQueryParams } from '@/types/user'

export function getUserList(params: UserQueryParams) {
  return request<{ list: User[]; total: number }>({
    url: '/users',
    method: 'GET',
    params
  })
}

export function getUserDetail(userId: number) {
  return request<{ user: User }>({
    url: `/users/${userId}`,
    method: 'GET'
  })
}

export function updateUserInfo(userId: number, data: UpdateUserParams) {
  return request({
    url: `/users/${userId}`,
    method: 'PUT',
    data
  })
}

export function updateUserStatus(userId: number, status: number) {
  return request({
    url: `/users/${userId}/status`,
    method: 'PUT',
    data: { status }
  })
}

export function changePassword(data: { oldPassword: string; newPassword: string }) {
  return request({
    url: '/users/password',
    method: 'PUT',
    data
  })
}

export function bindStudentId(data: { studentId: string }) {
  return request({
    url: '/users/bind-student-id',
    method: 'POST',
    data
  })
}
