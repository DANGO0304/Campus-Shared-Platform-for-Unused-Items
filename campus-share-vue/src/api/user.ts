import apiService from './request'
import type { UserDetailResponse } from './auth'

export interface UpdateProfileRequest {
  nickname?: string
  phone?: string
  email?: string
  avatar?: File
}

export interface ChangePasswordRequest {
  oldPassword: string
  newPassword: string
}

export interface RealNameAuthRequest {
  realName: string
  idCardNumber: string
}

export interface RealNameAuthResponse {
  id: number
  user: any
  realName: string
  idCardNumber: string
  idCardFrontUrl: string
  idCardBackUrl: string
  studentCardUrl: string
  status: number
  rejectReason?: string
  handler?: any
  createTime: string
  updateTime: string
}

export interface UserCreditResponse {
  userId: number
  currentScore: number
  creditLevel: string
  totalCompletedOrders: number
  positiveReviews: number
  neutralReviews: number
  negativeReviews: number
  complaintsReceived: number
  lateReturns: number
}

export const updateProfile = (data: UpdateProfileRequest) => {
  const formData = new FormData()
  if (data.nickname) formData.append('nickname', data.nickname)
  if (data.phone) formData.append('phone', data.phone)
  if (data.email) formData.append('email', data.email)
  if (data.avatar) formData.append('avatar', data.avatar)
  return apiService.put<UserDetailResponse>('/users/me', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export const changePassword = (data: ChangePasswordRequest) => {
  return apiService.put<void>('/users/me/password', data)
}

export const getUserDetail = (userId: number) => {
  return apiService.get<UserDetailResponse>(`/users/${userId}`)
}

export const getUserCredit = (userId: number) => {
  return apiService.get<UserCreditResponse>(`/users/${userId}/credit`)
}

export const submitRealNameAuth = (data: RealNameAuthRequest) => {
  const formData = new FormData()
  formData.append('realName', data.realName)
  formData.append('idCardNumber', data.idCardNumber)
  return apiService.post<void>('/auth/real-name', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export const getUserRealNameAuthStatus = () => {
  return apiService.get<RealNameAuthResponse>('/auth/real-name/status')
}