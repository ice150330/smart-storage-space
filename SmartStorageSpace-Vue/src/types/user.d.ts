export interface User {
  id: number
  username: string
  realName: string
  studentId: string
  phone: string
  email: string
  role: number
  status: number
  avatarUrl?: string
  createTime: string
  updateTime: string
}

export interface LoginForm {
  username: string
  password: string
}

export interface RegisterForm {
  username: string
  password: string
  realName: string
  studentId: string
  phone: string
  email?: string
  verifyCode: string
}

export interface AuthResponse {
  token: string
  user: User
}

export interface UpdateUserParams {
  realName?: string
  phone?: string
  email?: string
}

export interface UserQueryParams {
  page?: number
  pageSize?: number
  keyword?: string
  role?: number
  status?: number
}

export interface ApiResponse<T = unknown> {
  code: number
  message: string
  data: T
}

export interface PageResult<T> {
  list: T[]
  total: number
  page: number
  pageSize: number
}
