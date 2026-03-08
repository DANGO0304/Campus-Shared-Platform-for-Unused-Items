import apiService from './request'
import type { PageResponse } from './item'

export interface OrderCreateRequest {
  itemId: number
  startDate: string
  endDate: string
  message?: string
}

export interface OrderCancelRequest {
  reason: string
}

export interface OrderSimpleResponse {
  id: number
  orderNo: string
  item: any
  renter: any
  owner: any
  status: string
  rentalType: string
  totalAmount: number
  depositAmount: number
  startDate: string
  endDate: string
  createTime: string
}

export interface OrderDetailResponse extends OrderSimpleResponse {
  unitPrice: number
  rentalDays: number
  actualReturnDate?: string
  renterConfirmTime?: string
  ownerConfirmTime?: string
  cancelReason?: string
  cancelTime?: string
  updateTime: string
  payments: any[]
}

export interface OrderPaymentResponse {
  id: number
  paymentType: string
  amount: number
  payerId: number
  payeeId?: number
  paymentStatus: string
  notes?: string
  createTime: string
  completeTime?: string
}

export const createOrder = (data: OrderCreateRequest) => {
  return apiService.post<OrderDetailResponse>('/orders', data)
}

export const confirmOrder = (orderId: number) => {
  return apiService.put<OrderDetailResponse>(`/orders/${orderId}/confirm`)
}

export const pickupOrder = (orderId: number) => {
  return apiService.put<OrderDetailResponse>(`/orders/${orderId}/pickup`)
}

export const returnOrder = (orderId: number) => {
  return apiService.put<OrderDetailResponse>(`/orders/${orderId}/return`)
}

export const cancelOrder = (orderId: number, data: OrderCancelRequest) => {
  return apiService.put<OrderDetailResponse>(`/orders/${orderId}/cancel`, data)
}

export const getOrderDetail = (orderId: number) => {
  return apiService.get<OrderDetailResponse>(`/orders/${orderId}`)
}

export const getUserOrders = (params: {
  role?: 'RENTER' | 'OWNER' | 'ALL'
  status?: string
  page?: number
  size?: number
}) => {
  return apiService.get<PageResponse<OrderSimpleResponse>>('/orders', params)
}