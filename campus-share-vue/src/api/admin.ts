import apiService from './request'
import type { PageResponse } from './item'
import type { UserDetailResponse } from './auth'
import type { ItemSimpleResponse } from './item'
import type { OrderSimpleResponse } from './order'
import type { ComplaintResponse } from './complaint'

export interface AdminUserQueryRequest {
  keyword?: string
  status?: number
  isVerified?: boolean
  page?: number
  size?: number
}

export interface AdminUserStatusRequest {
  userId: number
  status: number
  reason?: string
}

export interface AdminItemQueryRequest {
  keyword?: string
  categoryId?: number
  status?: string
  isVerified?: boolean
  ownerId?: number
  page?: number
  size?: number
}

export interface AdminItemVerifyRequest {
  itemId: number
  pass: boolean
  rejectReason?: string
}

export interface AdminOrderQueryRequest {
  orderNo?: string
  itemId?: number
  renterId?: number
  ownerId?: number
  status?: string
  startDate?: string
  endDate?: string
  page?: number
  size?: number
}

export interface AdminComplaintQueryRequest {
  status?: string
  complaintType?: string
  reporterId?: number
  reportedUserId?: number
  page?: number
  size?: number
}

export interface AdminComplaintHandleRequest {
  complaintId: number
  handlingResult?: string
  punishmentType?: 'WARNING' | 'DEDUCTION' | 'FREEZE' | 'BAN'
  deductionPoints?: number
  freezeDays?: number
}

export interface DashboardStatsResponse {
  userCount: number
  itemCount: number
  availableItemCount: number
  orderCount: number
  completedOrderCount: number
  totalTransactionAmount: number
  orderStatusStats: Record<string, number>
  itemCategoryStats: Record<string, number>
}

// 用户管理
export const adminGetUsers = (params: AdminUserQueryRequest) => {
  return apiService.get<PageResponse<UserDetailResponse>>('/admin/users', params)
}

export const adminUpdateUserStatus = (data: AdminUserStatusRequest) => {
  return apiService.put<void>('/admin/users/status', data)
}

export const adminResetPassword = (userId: number, newPassword: string) => {
  return apiService.put<void>(`/admin/users/${userId}/reset-password`, { newPassword })
}

// 物品审核
export const adminGetItems = (params: AdminItemQueryRequest) => {
  return apiService.get<PageResponse<ItemSimpleResponse>>('/admin/items', params)
}

export const adminVerifyItem = (data: AdminItemVerifyRequest) => {
  return apiService.put<void>('/admin/items/verify', data)
}

export const adminOffShelfItem = (itemId: number, reason: string) => {
  return apiService.put<void>(`/admin/items/${itemId}/off-shelf`, { reason })
}

// 订单管理
export const adminGetOrders = (params: AdminOrderQueryRequest) => {
  return apiService.get<PageResponse<OrderSimpleResponse>>('/admin/orders', params)
}

export const adminResolveDispute = (orderId: number, resolution: string, compensationToRenter?: number, compensationToOwner?: number) => {
  return apiService.put<void>(
    `/admin/orders/${orderId}/resolve-dispute`,
    { resolution, compensationToRenter, compensationToOwner }
  )
}

// 举报管理
export const adminGetComplaints = (params: AdminComplaintQueryRequest) => {
  return apiService.get<PageResponse<ComplaintResponse>>('/admin/complaints', params)
}

export const adminHandleComplaint = (data: AdminComplaintHandleRequest) => {
  return apiService.put<void>('/admin/complaints/handle', data)
}

// 仪表盘
export const getDashboardStats = () => {
  return apiService.get<DashboardStatsResponse>('/admin/dashboard/stats')
}