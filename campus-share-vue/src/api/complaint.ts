import apiService from './request'
import type { PageResponse } from './item'

export interface ComplaintCreateRequest {
  reportedUserId: number
  relatedOrderId?: number
  complaintType: 'FRAUD' | 'ITEM_MISMATCH' | 'BREACH_OF_CONTRACT' | 'HARASSMENT' | 'OTHER'
  description: string
  evidences?: File[]
}

export interface ComplaintResponse {
  id: number
  reporter: any
  reportedUser: any
  relatedOrder?: any
  complaintType: string
  description: string
  evidenceUrls?: string[]
  status: string
  handler?: any
  handlingResult?: string
  punishmentType?: string
  punishmentDetails?: string
  createTime: string
  updateTime: string
}

export const createComplaint = (data: ComplaintCreateRequest) => {
  const formData = new FormData()
  formData.append('reportedUserId', String(data.reportedUserId))
  if (data.relatedOrderId) formData.append('relatedOrderId', String(data.relatedOrderId))
  formData.append('complaintType', data.complaintType)
  formData.append('description', data.description)
  data.evidences?.forEach(file => formData.append('evidences', file))
  return apiService.post<void>('/complaints', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export const getUserComplaints = (page = 1, size = 10) => {
  return apiService.get<PageResponse<ComplaintResponse>>('/complaints/my', { page, size })
}

export const getComplaintDetail = (complaintId: number) => {
  return apiService.get<ComplaintResponse>(`/complaints/${complaintId}`)
}