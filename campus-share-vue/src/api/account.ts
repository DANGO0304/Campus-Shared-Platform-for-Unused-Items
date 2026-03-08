import apiService from './request'
import type { PageResponse } from './item'

export interface RechargeRequest {
  amount: number
}

export interface WithdrawRequest {
  amount: number
  payPassword: string
}

export interface AccountDetailResponse {
  userId: number
  username: string
  availableBalance: number
  frozenBalance: number
  totalRecharge: number
  totalWithdraw: number
  hasPayPassword?: boolean
}

export interface TransactionResponse {
  id: number
  transactionNo: string
  type: string
  amount: number
  afterBalance: number
  afterFrozen: number
  relatedOrderId?: number
  relatedUserId?: number
  status: string
  notes?: string
  createTime: string
  completeTime?: string
}

export interface SetPayPasswordRequest {
  payPassword: string
}

export interface ChangePayPasswordRequest {
  payPassword: string
  oldPayPassword?: string
}

export const getAccountDetail = () => {
  return apiService.get<AccountDetailResponse>('/account/me')
}

export const recharge = (data: RechargeRequest) => {
  return apiService.post<TransactionResponse>('/account/recharge', data)
}

export const withdraw = (data: WithdrawRequest) => {
  return apiService.post<TransactionResponse>('/account/withdraw', data)
}

export const getTransactions = (params: { page?: number; size?: number }) => {
  return apiService.get<PageResponse<TransactionResponse>>('/account/transactions', params)
}

export const setPayPassword = (data: SetPayPasswordRequest) => {
  return apiService.post<void>('/account/pay-password', data)
}

export const changePayPassword = (data: ChangePayPasswordRequest) => {
  return apiService.post<void>('/account/pay-password/change', data)
}