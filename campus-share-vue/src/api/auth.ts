import apiService from './request'

export interface LoginRequest {
  username: string
  password: string
}

export interface RegisterRequest {
  username: string
  password: string
  studentId: string
  nickname: string
  phone?: string
  email?: string
  college?: string
  major?: string
}

export interface AuthResponse {
  userId: number
  username: string
  nickname: string
  token: string
  tokenType: string
  expiresIn: number
  roles: string[]
}

export interface UserDetailResponse {
  id: number
  username: string
  studentId: string
  nickname: string
  realName?: string
  avatarUrl?: string
  phone?: string
  email?: string
  college?: string
  major?: string
  grade?: string
  creditScore?: {
    currentScore: number
    creditLevel: string
  }
  accountBalance: number
  isRealNameVerified: boolean
  status: string
  createTime: string
}

export const login = (data: LoginRequest) => {
  return apiService.post<AuthResponse>('/auth/login', data)
}

export const register = (data: RegisterRequest) => {
  return apiService.post<AuthResponse>('/auth/register', data)
}

export const getCurrentUser = () => {
  return apiService.get<UserDetailResponse>('/auth/me')
}

export const forgotPassword = (data: { studentId: string }) => {
  return apiService.post<void>('/auth/forgot-password', data)
}